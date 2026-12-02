package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

/**
 * HiddenEvent stores a single instance of a secret event in the map, Each
 * instance is managed together by the {@link io.mapjhak.goosepatrol.managers.HiddenEventManager}
 */
public class HiddenEvent {

    private static final int BOSS_HEALTH = 5;
    private static final float BOSS_TIME_LIMIT = 30.0f;

    /**
     * How much bread is given to {@link io.mapjhak.goosepatrol.entities.Student}
     * when the boose is triggered.
     */
    private static final int BOSS_BREAD_GIVEN = BOSS_HEALTH + 1;
    
    /**
     * How much larger to make the boss goose.
     */
    private static final float BOSS_SCALE = 3.0f;

    /**
     * How close the student has to this event get for the sparkle hint to appear
     */
    private static final float HINT_RANGE = 96.0f;
    private static final int SPARKLE_COUNT = 6;

    private float hintStrength;
    private float hintTime;

    private Rectangle triggerArea;
    /**
     * The type of this event
     */
    private EventType eventType;

    /**
     * Set to true when this event is triggered as to not trigger it again
     */
    private boolean triggered;
    private boolean finished;
    private int points;
    private String message;

    private Goose bossGoose;
    private int bossHealth;
    private float bossTimer;

    /**
     * Creates a hidden event
     * @param triggerArea Area where this event will trigger
     * @param eventType The type of event (eg. bread stash, goose boss)
     */
    public HiddenEvent(Rectangle triggerArea, EventType eventType) {
        this.triggerArea = triggerArea;
        this.eventType = eventType;
        reset();
    }

    /**
     * @param student
     * @return true if the student can trigger this event
     */
    public boolean canTrigger(Student student) {
        // is player in the hidden event area? and has he never used that event before?
        return Intersector.overlaps(student.getCollision(), triggerArea) && !triggered;
    }

    /**
     * Triggers this event for a given
     * {@link io.mapjhak.goosepatrol.entities.Student}
     * @param student
     */
    public void triggerEvent(Student student) {
        triggered = true;
        hintStrength = 0.0f;

        if (eventType == EventType.BREAD_STASH) {
            student.changeSanity(25.0f);
            points = 100;
            message = "You found a secret bread stash! +100 points";
            finished = true;
        }
        else if (eventType == EventType.BOSS_GOOSE) {
            Vector2 spawn = new Vector2(triggerArea.x + triggerArea.width, triggerArea.y + triggerArea.height);
            bossGoose = new Goose(new TextureRegion(new Texture(Gdx.files.internal("goose.png"))), spawn, student);

            // set boss scaling
            bossGoose.getSprite().setScale(BOSS_SCALE);
            bossGoose.getSprite().setColor(1.0f, 0.45f, 0.45f, 1.0f);
            bossGoose.getCollision().setRadius(bossGoose.getCollision().radius * BOSS_SCALE);

            // give bread to the student to fight goose boss
            for (int i = 0; i < BOSS_BREAD_GIVEN; i++) {
                student.addItem(new Item(ItemType.SLICE_OF_BREAD));
            }

            bossHealth = BOSS_HEALTH;
            bossTimer = BOSS_TIME_LIMIT;
            message = "A boss goose appeared! Feed it " + BOSS_HEALTH + " times in "
                + (int) BOSS_TIME_LIMIT + " seconds! (+" + BOSS_BREAD_GIVEN + " bread)";
        }
    }

    /**
     * Updates this event
     * @param dt time since last tick
     * @param student to apply events to
     * @param projectiles for the boss goose to react to
     */
    public void update(float dt, Student student, Array<Projectile> projectiles) {
        updateHint(dt, student);
        if (bossGoose == null) return;

        bossTimer -= dt;

        bossGoose.tick(dt);

        if (bossGoose.collidesWith(student) && student.onGooseContact()) {
            SfxMusic.studentHit.play(0.5f);
        }

        // check hitbox
        for (int idx = projectiles.size - 1; idx >= 0; --idx) {
            Projectile projectile = projectiles.get(idx);

            // food only
            if (projectile.data.gooseAttractionRadius <= 0.0f) continue;

            if (projectile.collidesWith(bossGoose)) {
                projectiles.removeIndex(idx);
                bossHealth--;
            }
        }

        // The fight ends when the boss if fed enough times or time runs out
        if (bossHealth <= 0) {
            points = 500;
            message = "Bread wins! The boss goose is too full to chase you. +500 points";
            endBossFight();
        }
        else if (bossTimer <= 0.0f) {
            points = -250;
            message = "Too slow! The boss goose honks in victory. -250 points";
            endBossFight();
        }
    }

    private void endBossFight() {
        disposeBoss();
        finished = true;
    }

    private void disposeBoss() {
        if (bossGoose != null) {
            bossGoose.getSprite().getTexture().dispose();
            bossGoose = null;
        }
    }

    /**
     * Draws this boss goose
     * @param batch to draw goose into
     */
    public void draw(SpriteBatch batch) {
        if (bossGoose != null) bossGoose.draw(batch);
    }

    /**
     * @param dt time since last frame
     * @param student to check hints for
     */
    private void updateHint(float dt, Student student) {
        hintStrength = 0.0f;
        if (triggered) return;

        // Measure from the closest point of the area, the hint grows
        // the same way from every side
        Vector2 position = student.getCentre();
        float nearestX = MathUtils.clamp(position.x, triggerArea.x, triggerArea.x + triggerArea.width);
        float nearestY = MathUtils.clamp(position.y, triggerArea.y, triggerArea.y + triggerArea.height);
        float distance = Math.max(0.0f, position.dst(nearestX, nearestY) - student.getCollision().radius);
        hintStrength = MathUtils.clamp(1.0f - distance / HINT_RANGE, 0.0f, 1.0f);
        // Wrap the timer at 60 secondsi the animations still loop smoothly
        hintTime = (hintTime + dt) % 60.0f;
    }

    /**
     * Draws the glow around events as hints
     * @param shape renderer for the glow shapes
     */
    public void drawGlow(ShapeRenderer shape) {
        if (triggered || hintStrength <= 0.0f) return;

        // pulse goes from 0 to 1 and back once every second
        float pulse = 0.5f + 0.5f * MathUtils.sin(hintTime * MathUtils.PI2);
        shape.setColor(1.0f, 0.8f, 0.25f, hintStrength * (0.12f + 0.1f * pulse));
        shape.rect(triggerArea.x, triggerArea.y, triggerArea.width, triggerArea.height);

        // Small plus shaped sparkles that drift upwards and twinkle
        for (int i = 0; i < SPARKLE_COUNT; i++) {
            float phase = (hintTime * 0.5f + i / (float) SPARKLE_COUNT) % 1.0f;
            float twinkle = MathUtils.sin(phase * MathUtils.PI);
            // 0.618 and 0.382 spread the sparkles around the area without lining them up
            float x = triggerArea.x + triggerArea.width * (0.15f + 0.7f * ((i * 0.618f) % 1.0f));
            float y = triggerArea.y + triggerArea.height * (0.15f + 0.7f * ((i * 0.382f) % 1.0f))
                + phase * 6.0f;
            float size = 1.0f + 2.5f * twinkle;
            shape.setColor(1.0f, 0.94f, 0.6f, hintStrength * twinkle);
            shape.rect(x - size, y - 0.5f, size * 2.0f, 1.0f);
            shape.rect(x - 0.5f, y - size, 1.0f, size * 2.0f);
        }
    }


    /**
     * Resets the event, and sets it to being untriggered.
     */
    public void reset() {
        disposeBoss();
        triggered = false;
        finished = false;
        points = 0;
        message = "";
        bossHealth = 0;
        bossTimer = 0.0f;
        hintStrength = 0.0f;
        hintTime = 0.0f;
    }

    public void dispose() {
        disposeBoss();
    }

    // getters
    public boolean isTriggered()  { return triggered; }
    public boolean isFinished()   { return finished; }
    public int getPoints()        { return points; }
    public String getMessage()    { return message; }
    public EventType getType()    { return eventType; }
    public Rectangle getTriggerArea() { return triggerArea; }

    // HUD methods
    public boolean isBossActive() { return bossGoose != null; }
    public int getBossHealth()    { return bossHealth; }
    public float getBossTimer()   { return Math.max(0.0f, bossTimer); }

    /**
     * EventType stores the types of events possible
     */
    public enum EventType {
        BREAD_STASH,
        BOSS_GOOSE
    }
}
