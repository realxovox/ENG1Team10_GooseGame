package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.SfxMusic;

/**
 * Student class. Stores the player character, its inventory and sanity.
 * Handles movement, aiming and item use. Inputs are managed by
 * {@link io.mapjhak.goosepatrol.components.StudentController}
 */
public class Student extends Entity {

    // pixels per second at full sanity
    private static final float BASE_SPEED = 150.0f;

    // speed multiplier at zero sanity
    private static final float MIN_SPEED_FACTOR = 0.6f;

    private static final float ACCELERATION_RATE = 10f;
    private static final float DECCELERATION_RATE = 25f;

    // sanity works as the student's health
    private static final float MAX_SANITY = 100.0f;

    // below this the student is "flustered"
    private static final float FLUSTERED_THRESHOLD = 30.0f;

    // sanity lost each time a goose touches the student
    private static final float GOOSE_CONTACT_SANITY_LOSS = 5.0f;

    // short safe window after a goose touches the student, in seconds
    private static final float STARTLED_DURATION = 1.0f;

    // sprite flickers per second while startled
    private static final float FLICKER_RATE = 10.0f;

     // How many items the student can carry
    public static final int MAX_INVENTORY_SIZE = 10;

    // pixels per second
    private static final float THROW_SPEED = 100.0f;

    private static final ItemType[] STARTING_ITEMS = {
        ItemType.RUBBER_CHICKEN,
        ItemType.SLICE_OF_BREAD,
        ItemType.SLICE_OF_BREAD,
        ItemType.SLICE_OF_BREAD
    };

    // visuals
    private static final String WALK_ANIM_PATH = "animations/student/walk.png";
    private static final String THROW_ANIM_PATH = "animations/student/throw.png";
    private static final int SLICE_SIZE = 25;
    private static final int WALK_SLICES_X = 1;
    private static final int WALK_SLICES_Y = 12;
    private static final int THROW_SLICES_X = 2;
    private static final int THROW_SLICES_Y = 4;

    // animation
    private static final float WALK_FRAME_T = 0.35f;
    private static final float THROW_FRAME_T = 0.05f;

    private static Animation<TextureRegion> walkAnimation;
    private static Animation<TextureRegion> throwAnimation;
    private static float walkTimer = 0.0f;
    // starts above the throw animation length, the student
    // starts with walk animation and not a throw
    private static float throwTimer = WALK_FRAME_T * WALK_SLICES_X * WALK_SLICES_Y + 0.1f;

    // hitbox radius relative to sprite size
    private static final float HITBOX_SCALE = 0.35f;

    // regular arrays suffice as student has fixed inventory.
    private final Item[] items = new Item[MAX_INVENTORY_SIZE];

    private int selectedSlot = 0;
    private int itemsUsed = 0;

    // how many times each item type is used
    private final int[] itemsUsedByType = new int[ItemType.values().length];

    private float sanity = MAX_SANITY;
    private float startledTimer = 0.0f;

    private Vector2 moveVelocity = new Vector2();
    private final Vector2 moveDirection = new Vector2();
    private Rectangle movementBounds = null;

    private boolean flusteredCheck = false;

    /**
     * Creates this student with full sanity and starting items
     * @param spawnPoint where the student starts, copied into its centre
     */
     public Student(Vector2 spawnPoint) {
        this(loadTextures(), spawnPoint);
    }

    /**
     * Creates this student with an initial animation frame
     * @param texture to use for the student
     * @param spawnPoint where the student starts, copied into its centre
     */
    private Student(TextureRegion texture, Vector2 spawnPoint) {
        super(texture, spawnPoint.cpy(), 0.0f, hitboxRadius(texture));

        for (ItemType type : STARTING_ITEMS) {
            addItem(new Item(type));
        }
    }

    // Movement and Aiming

    /**
     * Sets movement direction. Normalised so diagonal movement is not faster
     * @param pos direction to move in, (0, 0) to stop
     */
    public void setMoveDirection(Vector2 pos) {
        moveDirection.set(pos);

        // normalise so walking diagonally is not faster than walking straight.
        if (!moveDirection.isZero()) {
            moveDirection.nor();
        }
    }

    /**
     * @return movement direction, not a copy
     */
    public Vector2 getMoveDirection() {
        return moveDirection;
    }


    /**
     * Turns the student towards a point, keeping its aim if the point is very close
     * @param aim point to face in world coordinates
     */
    public void aimAt(Vector2 aim) {
        // the cursor is exactly on the student so keep the old aim.
        if (aim.epsilonEquals(getCentre(), 2.0f)) {
            return;
        }

        setRotation(
            aim.cpy().sub(getCentre()).angleRad()
        );
    }

    /**
     * Sets the area the student can move within
     * @param bounds to copy for movement, null to remove bounds
     */
    public void setMovementBounds(Rectangle bounds) {
        movementBounds = (bounds == null) ? null : new Rectangle(bounds);
    }

    /**
     * @return movement speed in px/s, reduced when sanity is low
     */
    public float getCurrentSpeed() {
        float sanityRatio = sanity / MAX_SANITY;
        return  BASE_SPEED * MathUtils.lerp(MIN_SPEED_FACTOR, 1.0f, sanityRatio);
    }

    // Sanity

    //getter
    public float getSanity() {
        return sanity;
    }

    public float getMaxSanity() {
        return MAX_SANITY;

    }

    /**
     * Sets sanity keeping it between 0 and the maximum
     * @param newSanity to set
     */
    public void setSanity(float newSanity) {
        sanity = MathUtils.clamp(newSanity, 0.0f, MAX_SANITY);
    }

    /**
     * Changes sanity keeping it between 0 and the maximum
     * @param deltaSanity amount to add, negative to reduce sanity
     */
    public void changeSanity(float deltaSanity) {
        setSanity(sanity + deltaSanity);
    }

    /**
     * @return true if sanity is below the flustered threshold
     */
    public boolean isFlustered() {
        return sanity < FLUSTERED_THRESHOLD;
    }

    /**
     * @return true while the student is startled and ignores any more goose contact
     */
    public boolean isStartled() {
        return startledTimer > 0.0f;
    }

    /**
     * Reduces sanity on goose contact and starts a short safe window
     * @return true if contact was handled, false if already startled
     */
    public boolean onGooseContact() {
        if (isStartled()) {
            return false;
        }
        changeSanity(-GOOSE_CONTACT_SANITY_LOSS);
        startledTimer = STARTLED_DURATION;
        return true;
    }

    // Item Methods

    /**
     * Adds an item to the first empty slot
     * @param item to add to the inventory
     * @return true if added, false if item is null or inventory is full
     */
    public boolean addItem(Item item) {
        if (item == null) {
            return false;
        }
        for (int idx = 0; idx < MAX_INVENTORY_SIZE; ++idx) {
            if (items[idx] == null) {
                items[idx] = item;
                return true;
            }
        }
        return false; // every slot is full
    }

    /**
     * Gets an item from the inventory
     * @param index of the inventory slot, starting from 0
     * @return item in that slot, null if empty or invalid
     */
    public Item getItem(int index) {
        if (!isValidSlot(index)) {
            return null;
        }
        return items[index];
    }

    /**
     * @return inventory array directly null for empty slots
     */
    public Item[] getItems() {
        return items;
    }

    /**
     * Removes an item and shifts later items left. Moves selection back if empty
     * @param index of the slot to remove, starting from 0. Invalid indices are ignored
     */
    public void removeItem(int index) {
        if (!isValidSlot(index)) {
            return ;
        }

        for (int i = index; i < MAX_INVENTORY_SIZE - 1; ++i) {
            items[i] = items[i + 1];
        }

        items[MAX_INVENTORY_SIZE - 1] = null;

        // move slot back to first slot with an item (or the first slot if there's none)
        while (getSelectedItem() == null && selectedSlot > 0) selectedSlot--;
    }

    /**
     * Selects an inventory slot, even if empty. Invalid indices are ignored
     * @param index of the slot to select starting from 0
     */
    public void selectedSlot(int index) {
        if (isValidSlot(index)) {
            selectedSlot = index;
        }
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

     // gets the item selected by the player.
    public Item getSelectedItem() {
        return getItem(selectedSlot);
    }

    /**
     * @return total number of items thrown or consumed
     */
    public int getItemsUsed() {
        return itemsUsed;
    }

    /**
     * @param type of item to count, must not be null
     * @return number of that item type thrown or consumed
     */
    public int getItemsUsed(ItemType type) {
        return itemsUsedByType[type.ordinal()];
    }

    /**
     * Calculates where the selected projectile would land, it ignores collisions
     * @param out to store the landing point, unchanged if it cannot be calculated
     * @return true if the selected item is a projectile and the point was calculated
     */
    public boolean getLandingPoint(Vector2 out) {
        Item item = getSelectedItem();
        if (item == null || !item.data.isProjectile) {
            return false;
        }

        // the item flies at THROW_SPEED until its lifetime runs out, that is where it lands
        float distance = THROW_SPEED * item.data.projectileLifetime;
        out.set(MathUtils.cos(getRotation()), MathUtils.sin(getRotation()));
        out.scl(distance).add(getCentre());
        return true;
    }

    /**
     * Throws the selected item in the aim direction and removes it from inventory.
     * Updates use counts, starts the throw animation and plays a sound
     * @return projectile if thrown, null if the slot is empty or item cannot be thrown
     */
    public Projectile throwSelectedItem() {
        Item item = getSelectedItem();
        if (item == null || !item.data.isProjectile) {
            return null;
        }

        // reset animation timers
        throwTimer = 0.0f;
        walkTimer = 0.0f;

        // inventory items sit at (0, 0) move it to the student first, 
        // because Projectile copies its start position from the item.
        // cpy() makes sure the projectile never moves the student.
        item.setCentre(getCentre().cpy());
        item.setRotation(getRotation());

        Projectile projectile = item.toProjectile(this, THROW_SPEED);
        removeItem(selectedSlot);
        itemsUsed++;
        itemsUsedByType[item.data.type.ordinal()]++;
        SfxMusic.itemThrow.play(0.3f);
        return projectile;
    }


    /**
     * Uses the selected item for its sanity gain and removes it from inventory.
     * Updates use counts and plays a sound
     * @return true if an item was consumed
     */
    public boolean consumeSelectedItem() {
        Item item = getSelectedItem();
        if (item == null || !item.data.isConsumable) {
            return false;
        }

        changeSanity(item.data.sanityGain);
        removeItem(selectedSlot);
        itemsUsed++;
        itemsUsedByType[item.data.type.ordinal()]++;
        SfxMusic.studentConsume.play(0.5f);
        return true;
    }


    /**
     * Moves the student and updates timers, animations and appearance.
     * Plays a sound when the student becomes flustered
     * @param dt time since last frame in seconds
     * @see io.mapjhak.goosepatrol.entities.Entity#tick(float)
     */
    @Override
    public void tick(float dt) {
        if (startledTimer > 0.0f) {
            startledTimer = Math.max(0.0f, startledTimer - dt);
        }

        Vector2 targetVelocity = new Vector2(moveDirection).scl(getCurrentSpeed());

        // the student stops faster than they speed up,
        // which makes stopping feel sharp
        float frictionRate = moveDirection.isZero() ? DECCELERATION_RATE : ACCELERATION_RATE;

        moveVelocity.lerp(targetVelocity, Math.min(1.0f, frictionRate*dt));

        // usually the convention is to use Vector2 for positions
        // But in this case the code is much cleaner by just using two floats.
        float newX = getCentre().x + moveVelocity.x * dt;
        float newY = getCentre().y + moveVelocity.y * dt;

        if (movementBounds != null) {
            // clamp with the radius so the whole hitbox stays inside.
            float radius = getCollision().radius;
            newX = MathUtils.clamp(newX, movementBounds.x + radius, movementBounds.x + movementBounds.width - radius);
            newY = MathUtils.clamp(newY, movementBounds.y + radius, movementBounds.y + movementBounds.height - radius);
        }

        setCentre(new Vector2(newX, newY));

        if (!moveVelocity.isZero(0.01f)) {
            // walk animation plays faster when the student moves faster
            walkTimer += moveVelocity.len() / 20.0f * dt;
        }
        else {
            walkTimer = 0.0f;
        }
        throwTimer += dt;

        updateAppearance();

        // play the fluster sound only once, at the moment the student becomes flustered
        boolean flustered = isFlustered();
        if (flustered && !flusteredCheck) {
            SfxMusic.studentFluster.play(0.5f);
        }
        flusteredCheck = flustered;
    }

    // private helpers.
    /**
     * @param index of the slot to check
     * @return true if the index is within the inventory even if the slot is empty
     */
    private boolean isValidSlot(int index) {
        return index >= 0 && index < MAX_INVENTORY_SIZE;
    }

    /**
     * Updates animation tints the student red when flustered and flickers when startled
     */
    private void updateAppearance() {
        float green = 1.0f;
        float blue = 1.0f;
        float alpha = 1.0f;

        if (isFlustered()) {
            // red tint when sanity is low.
            green = 0.55f;
            blue = 0.55f;
        }
        if (isStartled()) {
            // flicker on and off while the safe window lasts.
            boolean faded = ((int) (startledTimer * FLICKER_RATE)) % 2 == 0;
            alpha = faded ? 0.35f : 1.0f;
        }

        // if throwTimer > total throw time, do a walk animation
        if (throwTimer > THROW_FRAME_T * THROW_SLICES_X * THROW_SLICES_Y ) {
            getSprite().setRegion(
                walkAnimation.getKeyFrame(walkTimer, true)
            );
        }
        else {
            getSprite().setRegion(
                throwAnimation.getKeyFrame(throwTimer, false)
            );
        }

        getSprite().setColor(1.0f, green, blue, alpha);
    }

    /**
     * Loads the walking and throwing animations
     * @return first walking frame for the student sprite
     */
    private static TextureRegion loadTextures() {
        // load sheet textures
        Texture walkSheet = new Texture(Gdx.files.internal(WALK_ANIM_PATH));
        Texture throwSheet = new Texture(Gdx.files.internal(THROW_ANIM_PATH));

        // split sheet into slices
        TextureRegion[][] walkSlices = TextureRegion.split(walkSheet, SLICE_SIZE, SLICE_SIZE);
        TextureRegion[][] throwSlices = TextureRegion.split(throwSheet, SLICE_SIZE, SLICE_SIZE);

        // flatten two-dimensional slice arrays into one-dimensional frame arrays
        TextureRegion[] walkFrames = new TextureRegion[WALK_SLICES_X * WALK_SLICES_Y];
        TextureRegion[] throwFrames = new TextureRegion[THROW_SLICES_X * THROW_SLICES_Y];


        for (int i = 0; i < WALK_SLICES_X * WALK_SLICES_Y; i++) {
            walkFrames[i] = walkSlices[i / WALK_SLICES_X][i % WALK_SLICES_X];
        }

        for (int i = 0; i < THROW_SLICES_X * THROW_SLICES_Y; i++) {
            throwFrames[i] = throwSlices[i / THROW_SLICES_X][i % THROW_SLICES_X];
        }

        // create animations
        walkAnimation = new Animation<TextureRegion>(WALK_FRAME_T, walkFrames);
        throwAnimation = new Animation<TextureRegion>(THROW_FRAME_T, throwFrames);

        return walkAnimation.getKeyFrame(0.0f);
    }

    /**
     * Alternative hitbox radius calculation for animations tehy are stored as
     * {@link com.badlogic.gdx.graphics.g2d.TextureRegion}
     * @param textureRegion to calculate the radius from
     * @return radius scaled down from half the shorter frame dimension
     */
    private static float hitboxRadius(TextureRegion textureRegion) {
        return Math.min(textureRegion.getRegionWidth(), textureRegion.getRegionHeight()) * HITBOX_SCALE * 0.5f;
    }

}
