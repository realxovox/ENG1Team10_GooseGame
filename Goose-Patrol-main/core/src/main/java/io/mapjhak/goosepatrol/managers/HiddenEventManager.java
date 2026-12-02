package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

/**
 * HiddenEventManager controls when hidden events ({@link io.mapjhak.goosepatrol.components.HiddenEvent})
 * get triggered and keeps track of how many are triggers, which ones are left to
 * be triggered
 */

public class HiddenEventManager {
    /**
     * How long messages apear
     */
    private static final float MESSAGE_DURATION = 4.0f;

    private Array<HiddenEvent> events;
    private int triggeredCount;
    private int score;

    private String message = "";
    private float messageTimer = 0.0f;


    public HiddenEventManager() {
        events = new Array<>();
        triggeredCount = 0;
        score = 0;
    }

    /**
     * Adds event to manager
     * @param event to add
     */
    public void addEvent(HiddenEvent event) {
        events.add(event);
    }

    public Array<HiddenEvent> getHiddenEvents() {
        return events;
    }


    /**
     * Checks if the player can trigger an event, if so updates count. Checks for
     * ongoing events too
     * @param dt time since last frame
     * @param student
     * @param projectiles
     */
    public void checkEvents(float dt, Student student, Array<Projectile> projectiles) {
        if (messageTimer > 0.0f) messageTimer -= dt;

        for (HiddenEvent event : events) {
            boolean wasFinished = event.isFinished();

            if (event.canTrigger(student)) {
                event.triggerEvent(student);
                triggeredCount++;
                showMessage(event.getMessage());
            }

            event.update(dt, student, projectiles);

            // add points
            if (!wasFinished && event.isFinished()) {
                score += event.getPoints();
                showMessage(event.getMessage());
            }
        }
    }

    /**
     * Draws the glow around secret events for each one
     * @param shape the renderer to draw the events
     */
    public void drawGlows(ShapeRenderer shape) {
        for (HiddenEvent event : events) {
            event.drawGlow(shape);
        }
    }

    /**
     * Displays a message on the screen for the duration of MESSAGE_DURATION.
     * @param text the string to show
     */
    private void showMessage(String text) {
        message = text;
        messageTimer = MESSAGE_DURATION;
    }

    /**
     * Draws anything from events that need to be drawn, such as the Boss Goose.
     * @param batch to draw into
     */
    public void draw(SpriteBatch batch) {
        for (HiddenEvent event : events) {
            event.draw(batch);
        }
    }

    // getters
    public int getTriggeredCount() { return triggeredCount; }
    public int getScore()          { return score; }
    public int getEventCount()     { return events.size; }

    public String getMessage() {
        return messageTimer > 0.0f ? message : "";
    }

    /**
     * @return a string describing the boss fight
     */
    public String getBossStatus() {
        for (HiddenEvent event : events) {
            if (event.isBossActive()) {
                return "Boss goose needs " + event.getBossHealth() + " more bread | "
                    + (int) Math.ceil(event.getBossTimer()) + "s left";
            }
        }
        return "";
    }

    /**
     * Reset events for a new game
     */
    public void resetEvents() {
        triggeredCount = 0;
        score = 0;
        message = "";
        messageTimer = 0.0f;
        for (HiddenEvent event : events) {
            event.reset();
        }
    }

    public void dispose() {
        for (HiddenEvent event : events) {
            event.dispose();
        }
    }
}
