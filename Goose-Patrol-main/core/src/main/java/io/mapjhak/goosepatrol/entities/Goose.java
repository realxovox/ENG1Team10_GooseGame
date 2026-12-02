package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;


// Goose class. one hungry goose, the main "enemy" of the game.
// Geese never get hurt. they get fed instead and a full goose calms down and walks away.
// GooseManager creates the geese and tells them about food and scares so this class only decides how goose reacts.

/**
 * Goose class. Stores one instance of a goose, the main "enemy" of the game.
 * They can be fed or scared away.
 * {@link io.mapjhak.goosepatrol.managers.GooseManager} manages an
 * {@link com.badlogic.gdx.utils.Array} of geese.
 */

public class Goose extends Entity {

    /**
     * State is a list of the states a goose can be in
     */
    public enum State {
        CHASING, // walking towards the student
        DISTRACTED, // walking towards food on the ground
        FLEEING, // running away from something scary
        LEAVING, // full and calm, walking away before it disappears
    }


    /**
     * How full a goose needs to get for it to disperse
     */
    private static final float MAX_SATIETY = 100.0f;

    /**
     * How full a goose gets with each food item
     */
    private static final float FOOD_SATIETY = 50.0f;


    /**
     * Speed in px/s. Faster when fleeing and slower when leaving disinterested
     */
    private static final float CHASE_SPEED = 100.0f; // also for walking to food
    private static final float FLEE_SPEED = 160.0f;
    private static final float LEAVE_SPEED = 80.0f;

    // timers


    private static final float DIGEST_DURATION = 4.0f;
    private static final float FLEE_DURATION = 3.0f;
    private static final float LEAVE_DURATION = 3.0f;
    private static final float EAT_DURATION = 3.0f;

    /**
     * The size difference between the collision geometry and the sprite size.
     * This is typical of bullet hell games
     */
    private static final float HITBOX_SCALE = 0.35f;

    /**
     * The student that the geese target
     */
    private final Student target;
    private State state = State.CHASING;
    private float satiety = 0.0f;

    private float digestTimer = 0.0f;
    private float stateTimer = 0.0f; // counts down while FLEEING or LEAVING
    private float eatTimer = 0.0f;

    public float attackTimer = 0.0f;
    public float walkTimer = 0.0f;

    private final Vector2 foodPosition = new Vector2();
    private final Vector2 scarePosition = new Vector2();

    // reused every frame for the movement step so no new objects each tick
    private final Vector2 movement = new Vector2();

    /**
     * Creates this goose
     * @param textureRegion to use for this goose, for animated textures
     * @param spawnPoint where the goose exists
     * @param target sets its target as the student
     */
    public Goose(TextureRegion textureRegion, Vector2 spawnPoint, Student target) {
        super(textureRegion, spawnPoint.cpy(), 0.0f, hitboxRadius(textureRegion));
        this.target = target;
    }

    // Reactions

    /**
     * Distracts this goose to a piece of food if it's not full
     * @param food to distract it
     */
    public void distractTo(Vector2 food) {
        if (state != State.CHASING || isDigesting()) {
            return;
        }
        foodPosition.set(food);
        state = State.DISTRACTED;
    }

    /**
     * Forgets the food this goose was chasing when it disappears
     */
    public void forgetFood() {
        if (state == State.DISTRACTED) {
            state = State.CHASING;
        }
    }

    /**
     * Sets attach timers, this is a visual-only method used for timing the
     * attack animation
     */
    public void attack() {
        attackTimer = 0.0f;
        walkTimer = 0.0f;
    }

    /**
     * @return true if the goose wants food (chasing or distracted and not digesting)
     */
    public boolean wantsFood() {
        return (state == State.CHASING || state == State.DISTRACTED) && !isDigesting();
    }

    /**
     * Called every frame to eat some food
     * @param dt time since last frame
     * @return result of feed()
     */
    public boolean eat(float dt) {
        eatTimer += dt;
        if (eatTimer < EAT_DURATION) {
            return false;
        }
        return feed();
    }

    /**
     * Feeds food to the goose and updates its state accordingly
     * @return true if the goose consumed the food
     */
    public boolean feed() {
        if (!wantsFood()) {
            return false;
        }

        satiety = Math.min(satiety + FOOD_SATIETY, MAX_SATIETY);

        if (satiety >= MAX_SATIETY) {
            state = State.LEAVING;
            stateTimer = LEAVE_DURATION;
        } else {
            // not full yet, so it goes back to the student for a while
            // this stops the player from just spamming food
            state = State.CHASING;
            digestTimer = DIGEST_DURATION;
        }
        return true;

    }

    /**
     * Scares this goose away from a certain point
     * @param point to scare this goose away from
     */
    public void scareFrom(Vector2 point) {
        if (state == State.LEAVING) {
            return;
        }
        scarePosition.set(point);
        state = State.FLEEING;
        stateTimer = FLEE_DURATION;
    }

    // Getters

    public State getState() {
        return state;
    }

    public float getSatiety() {
        return satiety;
    }

    public float getMaxSatiety() {
        return MAX_SATIETY;
    }

    public boolean isDigesting() {
        return digestTimer > 0.0f;
    }

    // a leaving goose is calm so touching it costs no sanity
    public boolean isHarmless() {
        return state == State.LEAVING;
    }

    // true once a leaving goose has walked away, GooseManager then removes it
    public boolean isDispersed() {
        return state == State.LEAVING && stateTimer <= 0.0f;
    }

    /**    (non-Javadoc)
     * A goose tick
     * @see io.mapjhak.goosepatrol.entities.Entity#tick(float)
     */
    @Override
    public void tick(float dt) {
        if (isDispersed()) {
            return; // already gone, waiting to be removed
        }

        // tick only runs when the goose isn't eating, 
        // thus eating has to start again from zero
        eatTimer = 0.0f;
        attackTimer += dt;
        // walk animation plays faster when goose moves faster
        walkTimer += dt * getSpeed() / 100.0f;

        if (digestTimer > 0.0f) {
            digestTimer = Math.max(0.0f, digestTimer - dt);
        }

        switch (state) {
            case CHASING:
                moveTowards(target.getCentre(), CHASE_SPEED, dt);
                break;

            case DISTRACTED:
                // it touches the food (and eats it) before reaching the middle,
                // so getting to the middle while still distracted means the food is gone
                if (moveTowards(foodPosition, CHASE_SPEED, dt)) {
                    state = State.CHASING;
                }
                break;

            case FLEEING:
                moveAwayFrom(scarePosition, FLEE_SPEED, dt);
                stateTimer -= dt;
                if (stateTimer <= 0.0f) {
                    state = State.CHASING;
                }
                break;

            case LEAVING:
                moveAwayFrom(target.getCentre(), LEAVE_SPEED, dt);
                stateTimer -= dt;
                break;

        }
    }

    public float getSpeed() {
        switch (state) {
            case CHASING: return CHASE_SPEED;
            case DISTRACTED: return CHASE_SPEED;
            case FLEEING: return FLEE_SPEED;
            case LEAVING: return LEAVE_SPEED;
            default: return 0.0f;
        }
    }

    // Private Helpers


    /**
     * Move this goose to a point
     * @param point to move toward
     * @param speed to move with
     * @param dt time since last frame
     * @return true if goose has arrived at that point
     */
    private boolean moveTowards(Vector2 point, float speed, float dt) {
        float step = speed *dt;
        movement.set(point).sub(getCentre());
        boolean arrives = movement.len() <= step;

        // limit() means it stops on the point instead of walking past it
        movement.limit(step);
        applyMovement();
        return arrives;
    }


    /**
     * Move this goose away from a point
     * @param point to move away from
     * @param speed to move with
     * @param dt time since last frame
     */
    private void moveAwayFrom(Vector2 point, float speed,float dt) {
        movement.set(getCentre()).sub(point);
        if (movement.isZero()) {
            // standing right on the point so any direction will do
            movement.setToRandomDirection();
        }
        movement.setLength(speed * dt);
        applyMovement();
    }


    /**
     * Moves by the movement vector and turns the sprite to face that way.
     */
    private void applyMovement() {
        moveCentre(movement);
        if (!movement.isZero()) {
            getSprite().setRotation(movement.angleDeg());
        }
    }

    /**
     * Alternatve hitbox radius calculation for a
     * {@link com.badlogic.gdx.graphics.g2d.TextureRegion}
     * @param textureRegion
     * @return
     */
    private static float hitboxRadius(TextureRegion textureRegion) {
        return Math.min(textureRegion.getRegionWidth(), textureRegion.getRegionHeight()) * HITBOX_SCALE * 0.5f;
    }
}
