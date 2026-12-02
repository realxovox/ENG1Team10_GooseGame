package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.SfxMusic;
import io.mapjhak.goosepatrol.components.Wave;
import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Student;



/**
 * GooseManager manages the geese that appear in the game, storing them as an
 * {@link com.badlogic.gdx.utils.Array} of {@link io.mapjhak.goosepatrol.entities.Goose}.
 */
public class GooseManager {
    // spawning

    private static final float MIN_SPAWN_DISTANCE = 200.0f; // a goose never appears right next to the student
    /**
     * How many times the goose spawning attempts to spawn a goose
     */
    private static final int SPAWN_ATTEMPTS = 10;

    /**
     * What points the geese could spawn in
     */
    private static final float[][] LAKE_SPAWN_POINTS = {
        { 136.0f, 88.0f }, { 168.0f, 56.0f }, { 216.0f, 40.0f },
        { 728.0f, 104.0f }, { 776.0f, 136.0f }, { 1000.0f, 88.0f }
    };
    
    private static final float SPAWN_JITTER = 6.0f;
    private static final float MIN_GOOSE_GAP = 18.0f; // geese keep at least this much space between each other so they dont stack on the same spot

    private final Array<Goose> geese = new Array<>();
    private final Student student;
    private final Rectangle bounds;

    private int dispersedCount = 0;

    // reused when picking a spawn point so no new objects each time
    private final Vector2 candidate = new Vector2();
    private final Vector2 bestSpawn = new Vector2();

    // goose animation parameters
    private static final String WALK_ANIM_PATH = "animations/goose/walk.png";
    private static final String THROW_ANIM_PATH = "animations/goose/attack.png";
    
    private static final int SLICE_SIZE = 25;
    private static final int SLICES_X = 2;
    private static final int SLICES_Y = 2;

    private static final float WALK_FRAME_T = 0.1f;
    private static final float ATTACK_FRAME_T = 0.15f;
    private static Animation<TextureRegion> walkAnimation;
    private static Animation<TextureRegion> attackAnimation;

    /**
     * A list of sound instances that helps the game keep track of which geese
     * are honking.
     */
    private final Array<Long> soundInstanceIDs = new Array<>();

    /**
     * Creates a new manager
     * @param student the student the geese will target
     * @param mapbounds the bounds of the map
     */
    GooseManager(Student student, Rectangle mapbounds) {
        this.student = student;
        this.bounds = new Rectangle(mapbounds);
        
        loadTextures();
    }


    /**
     * Called once per frame when the game is playing
     * @param dt time since last frame
     * @param groundItems items on the ground
     * @return true if the student lost sanity this frame
     */
    boolean update(float dt, Array<Item> groundItems) {
        boolean studentHit = false;

        // going backwards means removing a goose doesn't skip the next one
        // index loops are used on purpose: libGDX Arrays reuse their iterator so nested for each loops over them can break
        for (int i = geese.size - 1; i >= 0; i--) {
            Goose goose = geese.get(i);

            boolean eating = false;
            if (groundItems != null) {
                eating = reactToItems(goose, groundItems, dt);
            }

            // check if goose eat if not just make it move again
            if (!eating) {
                goose.tick(dt);
            }

            if (!goose.isHarmless() && goose.collidesWith(student)) {
                if (student.onGooseContact()) {
                    SfxMusic.studentHit.play(0.5f);
                    studentHit = true;
                    goose.attack();
                }
            }

            updateAnimations();

            if (goose.isDispersed()) {
                geese.removeIndex(i);
                removeSound(i);
                dispersedCount++;
            }
        }

        maintainGooseGap();
        updateSounds();

        return  studentHit;
    }

    /**
     * Scares all geese within a radius away from a point
     * @param point
     * @param radius
     */
    void scareAt(Vector2 point, float radius) {
        for (int i = 0; i < geese.size; i++) {
            Goose goose = geese.get(i);
            if (goose.getCentre().dst2(point) <= radius * radius) {
                goose.scareFrom(point);
            }
        }
    }

    /**
     * Drwas all geese
     * @param batch to draw on
     */
    void draw(SpriteBatch batch) {
        for (int i = 0; i < geese.size; i++){
            geese.get(i).draw(batch);
        }
    }

    Array<Goose> getGeese() {
        return geese;
    }

    // how many geese were fed until full and walked away
    int getDispersedCount() {
        return dispersedCount;
    }
    
    /**
     * Based on wave, spawn the appropriate amount of geese
     * @param wave
     */
    void spawnWave(Wave wave) {
        for (int i = 0; i < wave.gooseCount; i++) {
            spawnGoose();
        }
    }

    boolean isClear() {
        return geese.size == 0;
    }

    /**
     * Removes all geese from game
     */
    void clearGeese() {
        geese.clear();
        stopSounds();
    }

    // Private Helpers
    
    /**
     * Maintains a certain distance between each goose
     */
    private void maintainGooseGap () { 
        for (int i= 0; i< geese.size; i++) {
            for (int j = i+1; j< geese.size; j++) {
                Goose goose =geese.get(i);
                Goose other = geese.get(j);

                Vector2 push = goose.getCentre().cpy().sub(other.getCentre());
                float dist = push.len();

                if (dist >= MIN_GOOSE_GAP || dist == 0.0f) {
                    continue; 
                }

            // each goose is pushed away by half of the overlap
            push.setLength((MIN_GOOSE_GAP - dist) * 0.5f);
            goose.moveCentre(push);
            other.moveCentre(push.scl(-1.0f));
            }

           

        }

    }
    
    /**
     * Makes a goose react to the ground items
     * @param goose to react
     * @param groundItems for the goose to reach to
     * @param dt time since last frame
     * @return tryToEat(goose, groundItems, dt);
     */
    private boolean reactToItems(Goose goose, Array<Item> groundItems, float dt) {
        Item scary = findNearestInRange(goose, groundItems, true);
        if (scary != null) {
            goose.scareFrom(scary.getCentre());
        } else {
            Item food = findNearestInRange(goose, groundItems, false);
            if (food != null) {
                goose.distractTo(food.getCentre());
            }
        }

        return tryToEat(goose, groundItems, dt);
    }

    /**
     * Find either an attracting item within range or a scaring item within
     * range
     * @param goose the goose to find an item for
     * @param items the list of items on the ground
     * @param scary whether the item is scary or not
     * @return the item, if found, null otherwise
     */
    private Item findNearestInRange(Goose goose, Array<Item> items, boolean scary) {
        Item nearest = null;
        float nearestDist2 = Float.MAX_VALUE;

        for (int i = 0; i < items.size; i++) {
            Item item = items.get(i);
            if (!item.active) {
                continue; // this item doesn't affect geese in this way
            }

            float radius = scary ? item.data.gooseScareRadius : item.data.gooseAttractionRadius;
            if (radius <= 0.0f) {
                continue;
            }

            // squared distances avoid a square root for every check
            float dist2 = goose.getCentre().dst2(item.getCentre());
            if (dist2 <= radius * radius && dist2 < nearestDist2) {
                nearest = item;
                nearestDist2 = dist2;
            }
        }
        return nearest;
    }

    /**
     * Tries for a given goose to eat the food
     * @param goose
     * @param groundItems the list of items on the floor
     * @param dt time since last frame
     * @return true if the goose is currently eating
     */
    private boolean tryToEat(Goose goose, Array<Item> groundItems, float dt) {
        if (!goose.wantsFood()) {
            return false;
        }
        for (int i = 0; i < groundItems.size; i++) {
            Item item = groundItems.get(i);
            if (!isFood(item) || !goose.collidesWith(item)) {
                continue;
            }

            // eat() says yes once the goose has finished the food
            if (goose.eat(dt)) {
                // the other geese stood at this food get fed too, feed() ignores the ones that dont want it
                // we can remove this if u dont wanna have this feature i just thought it would make the game wayy 
                // more easier cuz rn it is super hard to get em out
                for (int j = 0; j < geese.size; j++) {
                    if (geese.get(j).collidesWith(item)) {
                        geese.get(j).feed();
                    }
                }
                groundItems.removeIndex(i); // geese that were walking to this food lose their targer and look for nearest food again
                forgetFoodForAll();
            }
            return true;
        }
        return false;
    }

    // only active items count, not pickups lying on the map
    private boolean isFood(Item item) {
        return item.active && item.data.gooseAttractionRadius > 0.0f;
    }

    /**
     * Makes all geese forget their food
     */
    private void forgetFoodForAll() {
        for (int i = 0; i < geese.size; i++) {
            geese.get(i).forgetFood();
        }
    }

    /**
     * Spawns a goose at a random point on the edge of the map, at least MIN_SPAWN_DISTANCE away from the student
     * on a very small map that may not be possible so it uses the furthest point it found
     */
    private void spawnGoose() {
        float bestDist2 = -1.0f;
        float minDist2 = MIN_SPAWN_DISTANCE * MIN_SPAWN_DISTANCE;

        for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
            randomLakePoint(candidate);
            float dist2 = candidate.dst2(student.getCentre());
            if (dist2 > bestDist2) {
                bestSpawn.set(candidate);
                bestDist2 = dist2;
            }
            if (dist2 >= minDist2) {
                break;
            }
        }

        // goose copies the spawn point so passing bestSpawn is safe
        geese.add(new Goose(walkAnimation.getKeyFrame(0.0f), bestSpawn, student));

        // add a sound instance for the spawned goose and set it to loop.
        long gooseSoundInstance = SfxMusic.honk.play(0.2f);
        soundInstanceIDs.add(gooseSoundInstance);
        SfxMusic.honk.setPitch(gooseSoundInstance, MathUtils.random(0.8f, 1.2f));
        SfxMusic.honk.setLooping(gooseSoundInstance, true);
    }

    /**
     * updates sounds for each goose
     */
    public void updateSounds() {
        for (int i = 0; i < geese.size; i++) {
            float gooseDist = geese.get(i).getCentre().dst(student.getCentre());

            // honks get quieter the further the goose is from student
            SfxMusic.honk.setVolume(soundInstanceIDs.get(i),
            MathUtils.clamp(
                5.0f / Math.max(gooseDist, 0.1f),
                0.0f, 1.0f)
            );
        }
    }

    /**
     * Stops all goose sounds
     */
    public void stopSounds() {
        for (int i = 0; i < soundInstanceIDs.size; i++) {
            SfxMusic.honk.stop(soundInstanceIDs.get(i));
        }
        soundInstanceIDs.clear();
    }

    /**
     * Removes a specific sound at index
     * @param index to remove
     */
    private void removeSound(int index) {
        SfxMusic.honk.stop(soundInstanceIDs.get(index));
        soundInstanceIDs.removeIndex(index);
    }

    /**
     * Pause all goose sounds
     */
    public void pauseSounds() {
        for (long soundID : soundInstanceIDs) {
            SfxMusic.honk.pause(soundID);
        }
    }

    /**
     * Resume all goose sounds
     */
    public void resumeSounds() {
        for (long soundID : soundInstanceIDs) {
            SfxMusic.honk.resume(soundID);
        }
    }

    /**
     * Updates all texture regions to animate the geese
     */
    public void updateAnimations() {
        for (Goose goose : geese) {
            if (goose.attackTimer > ATTACK_FRAME_T * SLICES_X * SLICES_Y) {
                goose.getSprite().setRegion(
                    walkAnimation.getKeyFrame(goose.walkTimer, true)
                );
            }
            else {
                goose.getSprite().setRegion(
                    attackAnimation.getKeyFrame(goose.attackTimer, false)
                );
            }
        }
    }
    
    private void randomLakePoint(Vector2 out) {
        int index = MathUtils.random(LAKE_SPAWN_POINTS.length - 1);
        out.set(LAKE_SPAWN_POINTS[index][0], LAKE_SPAWN_POINTS[index][1]);
        out.add(MathUtils.random(-SPAWN_JITTER, SPAWN_JITTER), MathUtils.random(-SPAWN_JITTER, SPAWN_JITTER));

        // if the jitter pushed the point off the mapi spawn on a map edge instead
        if (!bounds.contains(out)) {
            randomEdgePoint(out);
        }
    }

    /**
     * Puts a random edge from the map into out
     * @param out the Vector to put the value into
     */
    private void randomEdgePoint(Vector2 out) {
        float left = bounds.x;
            float right = bounds.x + bounds.width;
            float bottom = bounds.y;
            float top = bounds.y + bounds.height;

            switch (MathUtils.random(3)) {
                case 0:
                    out.set(MathUtils.random(left, right), bottom);
                    break;
                case 1:
                    out.set(MathUtils.random(left, right), top);
                    break;
                case 2:
                    out.set(left, MathUtils.random(bottom, top));
                    break;
                default:
                    out.set(right, MathUtils.random(bottom, top));
                    break;
        }
    }

    /**
     * Loads the texture regions for the geese animations
     */
    private static void loadTextures() {
        // load sheet textures
        Texture walkSheet = new Texture(Gdx.files.internal(WALK_ANIM_PATH));
        Texture attackSheet = new Texture(Gdx.files.internal(THROW_ANIM_PATH));

        // split sheet into slices
        TextureRegion[][] walkSlices = TextureRegion.split(walkSheet, SLICE_SIZE, SLICE_SIZE);
        TextureRegion[][] attackSlices = TextureRegion.split(attackSheet, SLICE_SIZE, SLICE_SIZE);

        // flatten two-dimensional slice arrays into one-dimensional frame arrays
        TextureRegion[] walkFrames = new TextureRegion[SLICES_X * SLICES_Y];
        TextureRegion[] attackFrames = new TextureRegion[SLICES_X * SLICES_Y];

        for (int i = 0; i < SLICES_X * SLICES_Y; i++) {
            // the goose sheets are read column by column, not row by row like student 
            walkFrames[i] = walkSlices[i % SLICES_X][i / SLICES_X];
            attackFrames[i] = attackSlices[i % SLICES_X][i / SLICES_X];
        }

        // create animations
        walkAnimation = new Animation<TextureRegion>(WALK_FRAME_T, walkFrames);
        attackAnimation = new Animation<TextureRegion>(ATTACK_FRAME_T, attackFrames);
    }
}
