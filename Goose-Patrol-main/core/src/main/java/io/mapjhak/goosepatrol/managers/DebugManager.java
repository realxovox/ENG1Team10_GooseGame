package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Goose;

/**
 * DebugManager is a tool created specifically for development to keep track of
 * collisions, add debugs tools to speed up testing, and track performance
 */

public class DebugManager {
    /**
     * If true, debug mode is enabled.
     */
    public static final boolean debugMode = false;

    /**
     * Controls gameplay speed in debug mode
     */
    public static final float speedFactor = 1.0f;

    /**
     * Controls if there is a geese removal key within debug mode
     */
    public static final boolean geeseRemoveKeyEnabled = false;

    private static final ShapeRenderer renderer = new ShapeRenderer();

    /**
     * Used to keep track of the last ten frame times
     */
    private static final float[] dt_queue = {1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};

    /**
     * @return the largest frame time out of the values in the queue
     */
    private static final float dt_queue_max() {
        float dt_max = -1.0f;
        for (float dt : dt_queue) if (dt_max < dt) dt_max = dt;

        return dt_max;
    }

    /**
     * @return the average frame time out of the values in the queue
     */
    private static final float dt_queue_avg() {
        float dt_avg = 0.0f;
        for (float dt : dt_queue) dt_avg += dt * 0.1f;

        return dt_avg;
    }

    /**
     * Draws four circles around one {@link com.badlogic.gdx.math.Circle}
     * using the {@link com.badlogic.gdx.graphics.glutils.ShapeRenderer}.
     * This makes the lines a little bit easier to see.
     * @param circle the circle to draw
     */
    private static final void drawCircle(Circle circle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.ellipse(
            circle.x - circle.radius + x / 2.6f,
            circle.y - circle.radius + y / 2.6f,
            circle.radius * 2,
            circle.radius * 2,
            16
        );
        }
    }

    /**
     * Draws four rectangles around one {@link com.badlogic.gdx.math.Rectangle}
     * usong the {@link com.badlogic.gdx.graphics.glutils.ShapeRenderer}.
     * This makes the lines a little bit easier to see.
     * @param rectangle
     */
    private static final void drawRect(Rectangle rectangle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.rect(rectangle.x + x / 2.0f, rectangle.y + y / 2.0f ,rectangle.width, rectangle.height);
        }

    }

    /**
     * Adds the most recent frame time to the frame queue
     * @param dt frame time to add
     */
    public static final void enqueue_dt(float dt) {
        for (int i = 0; i < dt_queue.length - 1; i++) {
            dt_queue[i + 1] = dt_queue[i];
        }

        dt_queue[0] = dt;
    }

    /**
     * Each tick, does the debug steps it has to do
     * @param game game statistics
     * @param hiddenEventManager hidden events
     * @param gameWalls the collision rectangles for game walls
     */
    public static final void tick(
        GameManager game,
        HiddenEventManager hiddenEventManager,
        Array<Rectangle> gameWalls
    ) {
        renderer.begin(ShapeType.Line);
        renderer.setProjectionMatrix(game.viewport.getCamera().combined);
        // 1. draw collision circles for geese
        for (Goose goose : game.getGeese()) {
            Circle gooseCircle = goose.getCollision();
            
            renderer.setColor(Color.BLUE);
            drawCircle(gooseCircle);
        }
        
        // 2. render student
        Circle studentCircle = game.getStudent().getCollision();
        renderer.setColor(Color.RED);
        drawCircle(studentCircle);

        // 3. render event regions
        renderer.setColor(0.0f, 1.0f, 0.5f, 1.0f);
        for (HiddenEvent hiddenEvent : hiddenEventManager.getHiddenEvents()) {
            drawRect(hiddenEvent.getTriggerArea());
        }

        renderer.setColor(Color.BLACK);
        // 4. render map collisions
        for (Rectangle gameWall : gameWalls) {
            drawRect(gameWall);
        }

        renderer.end();

        System.out.println("DEBUG: FPS data");
        System.out.println("AVG: " + 1.0f / dt_queue_avg());
        System.out.println("LOW: " + 1.0f / dt_queue_max());
    }
}
