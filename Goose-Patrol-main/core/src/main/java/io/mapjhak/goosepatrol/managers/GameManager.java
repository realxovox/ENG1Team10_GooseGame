package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.mapjhak.goosepatrol.components.GameMap;
import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.SfxMusic;
import io.mapjhak.goosepatrol.components.StudentController;
import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;
import io.mapjhak.goosepatrol.components.MapSettings;

/**
 * GameManager is the class that manages most aspects of the gameplay itself,
 * keeping track of Geese through {@link io.mapjhak.goosepatrol.managers.GooseManager},
 * the student using {@link io.mapjhak.goosepatrol.entities.Student}, etc.
 * 
 * It is used by {@link io.mapjhak.goosepatrol.screens.GameScreen} which properly
 * adds all the UI elements to it
 */

public class GameManager {

    public final Viewport viewport = new ExtendViewport(400.0f, 300.0f);

    /**
     * The {@link com.badlogic.gdx.graphics.g2d.SpriteBatch} used for rendering everything
     * in the game
     */
    private final SpriteBatch spriteBatch = new SpriteBatch();

    private final GameMap gameMap = new GameMap(MapSettings.getMapFile(), spriteBatch);
    private final Student student = new Student(new Vector2(
        464.0f,
        448.0f
    ));
    private final StudentController studentController = new StudentController(student, viewport);

    private final GooseManager gooseManager = new GooseManager(
        student,
    new Rectangle(
        0.0f,
        0.0f,
        gameMap.getWidth(),
        gameMap.getHeight()
    )
    );

    private final WaveManager waveManager = new WaveManager(gooseManager);

    private final HiddenEventManager hiddenEventManager = new HiddenEventManager();

    // the bread stash is in bottom right corner near that orange tiles cluster area
    // the boss goose is in the bottom right, more up bottom of the lake but closer to the edge

    private static final Rectangle BREAD_STASH_AREA = new Rectangle(752.0f, 208.0f, 32.0f, 32.0f);
    private static final Rectangle BOSS_GOOSE_AREA = new Rectangle(960.0f, 448.0f, 32.0f, 32.0f);

    // creates some fonts and layouts for the HUD text

    private final BitmapFont hudFont = new BitmapFont(Gdx.files.internal("goose-skin/lilita-hud.fnt"));
    private final GlyphLayout hudLayout = new GlyphLayout();
    private final Matrix4 hudMatrix = new Matrix4();
    private final ShapeRenderer shape = new ShapeRenderer();
    

    /**
     * Time since the beginning of the game.
     */
    private float elapsedTime = 0f;

    /**
     * How much time the player has in total
     */
    private final float timeLimit = 300f;

    /**
     * Items that are on the ground.
     */
    private Array<Item> groundItems = new Array<>();

    /**
     * Projectiles that are flying through the air.
     */
    private Array<Projectile> projectiles = new Array<>();

    /**
     * Where the student is aiming at.
     */
    private final Vector2 aimPoint = new Vector2();

    private static final float AIM_DOT_GAP = 6.0f;

    private boolean gameOver = false;

    /**
     * If false, the game is in it's paused state.
     */
    private boolean isRunning = false;

    private boolean started = false;

    /**
     * True if the mouse is hovering over the user interface.
     */
    private boolean mouseOverUi = false;

    public GameManager() {
        // add the hidden events to the map
        hiddenEventManager.addEvent(new HiddenEvent(new Rectangle(BREAD_STASH_AREA), HiddenEvent.EventType.BREAD_STASH));
        hiddenEventManager.addEvent(new HiddenEvent(new Rectangle(BOSS_GOOSE_AREA), HiddenEvent.EventType.BOSS_GOOSE));
    }

    /**
     * Begins running the game
     */
    public void startGame() {
        if (started) {
            return;
        }
        started = true;

        elapsedTime = 0f;

        waveManager.start();

        // geese start honking as soon as they spawn, so quiet them if the game is still paused
        if (!isRunning) {
            pause();
        }
    }

    /**
     * Places an item on the ground.
     * @param type the type of item to add
     * @param position where to place the item
     */
    public void createGroundItem(ItemType type, Vector2 position) {
        Item item = new Item(type);
        item.setCentre(position);

        groundItems.add(item);
    }

    /**
     * Uses an item based on what needs to be done.
     */
    public void useItem() {
        Item item = student.getSelectedItem();

        if (item.data.isConsumable) {
            student.consumeSelectedItem();
        }

        else if (item.data.isProjectile) {
            projectiles.add(student.throwSelectedItem());
        }
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public float getTimeLimit() {
        return timeLimit;
    }

    public float getRemainingTime() {
        return timeLimit - elapsedTime;
    }

    public boolean isRunning() {return isRunning;}

    public void setRunning(boolean running) {isRunning = running;}

    public void setMouseOverUi(boolean overUi) {
        mouseOverUi = overUi;
    }

    public void toggleRunning() {
        isRunning = !isRunning;
        if (isRunning) resume();
        else pause();
    }

    /**
     * @return how many waves it has been
     */
    public int getWaveNumber() {
        return waveManager.getWaveNumber();
    }

    /**
     * @return how much time until this wave is over
     */
    public float getWaveRemainingTime() {
        return waveManager.getRemainingTime();
    }

    /**
     * @return how many items in total were used this game
     */
    public int getItemsUsed() {
        return student.getItemsUsed();
    }

    /**
     * @param type the type to filter by
     * @return how many items of the type were used this game
     */
    public int getItemsUsed(ItemType type) {
        return student.getItemsUsed(type);
    }

    public Student getStudent() {
        return student;
    }

    public Array<Goose> getGeese() {
        return gooseManager.getGeese();
    }

    /**
     * @return how many events are triggered
     */
    public int getEventsTriggered() {
        return hiddenEventManager.getTriggeredCount();
    }

    /**
     * @return how many events there are in total
     */
    public int getEventCount() {
        return hiddenEventManager.getEventCount();
    }

    public int getEventScore() {
        return hiddenEventManager.getScore();
    }

    public String getEventMessage() {
        return hiddenEventManager.getMessage();
    }

    public boolean gameOver() {
        return gameOver;
    }

    /**
     * @return the appropriate ending message based on how the game ended
     */
    public String getEndMessage() {
        if (student.getSanity() == 0) {
            return "Your sanity ran out!";
        }
        if (elapsedTime >= timeLimit) {
            return "You survived!";
        }
        return "All waves cleared!";
    }

    /**
     * Runs one step (tick) of the game
     * @param dt time since last rame
     */
    public void tick(float dt) {
        dt = dt * DebugManager.speedFactor;

        if (elapsedTime < timeLimit) {
            elapsedTime += dt;

            if (elapsedTime > timeLimit) {
                elapsedTime = timeLimit;
            }
        }

        Projectile possibleProjectile = studentController.update(mouseOverUi);

        // move the student and undo the move if it ends up in a wall
        // gameMap.collidesWith() returns true when the spot is free,
        // trying x and y alone lets the student slide along walls
        float oldX = student.getCentre().x;
        float oldY = student.getCentre().y;
        student.tick(dt);

        if (!gameMap.collidesWith(student.getCollision())) {
            float newX = student.getCentre().x;
            float newY = student.getCentre().y;
            student.setCentre(new Vector2(newX, oldY));

            if (!gameMap.collidesWith(student.getCollision())) {
                student.setCentre(new Vector2(oldX, newY));
                if (!gameMap.collidesWith(student.getCollision())) {
                    student.setCentre(new Vector2(oldX, oldY));
                }
            }
        }

        // if there WAS a projectile generated, add it to the list of active projectiles

        if (possibleProjectile != null) {
            projectiles.add(possibleProjectile);
        }

        gooseManager.update(dt, groundItems);

        // for an array, removing elements explicitly in reverse order is safer.
        for (int idx = groundItems.size - 1; idx >= 0; --idx) {
            // if there are no items, break out of this loop
            if (groundItems.size == 0) break;

            groundItems.get(idx).tick(dt);

            // remove item and add it to inventory if student is close enough to pick up the item
            if (groundItems
                .get(idx)
                .getCentre()
                .dst(student.getCentre())
                <
                groundItems
                .get(idx)
                .data.pickUpRadius
                &&
                !groundItems.get(idx).active) {
                    student.addItem(groundItems.get(idx));
                    groundItems.removeIndex(idx);
            }

            // ..or remove an item if its lifetime is over
            else if (groundItems.get(idx).lifetime < 0.0f) groundItems.removeIndex(idx);
        }

        // move each projectile
        for (Projectile projectile : projectiles) {
            projectile.tick(dt);
        }

       // check hidden event triggers and update the boss fight
        hiddenEventManager.checkEvents(dt, student, projectiles);

        // check if any projectiles are past their lifetime. if they are
        // turn them into active items.

        for (int idx = projectiles.size - 1; idx >= 0; idx--) {
            if (projectiles.size == 0) break;

            if (projectiles.get(idx).lifetime < 0.0f) {
                groundItems.add(new Item(projectiles.get(idx)));
                if (projectiles.get(idx).data.type == ItemType.RUBBER_CHICKEN) {
                    SfxMusic.rubber.play();
                }
                projectiles.removeIndex(idx);
                SfxMusic.itemLand.play(0.5f);
            }
        }

        waveManager.update(dt);

        if (DebugManager.debugMode) DebugManager.enqueue_dt(dt);

        // game ends when time runs out, all waves are cleared or sanity reaches 0
        if (elapsedTime >= timeLimit || waveManager.isFinished() || student.getSanity() == 0) {
            gameOver = true;
        }

    }

    /**
     * Renders the current state of the game into the spritebatch.
     */
    public void render() {
        ScreenUtils.clear(Color.ORANGE);
        viewport.apply();
        OrthographicCamera camera =
        (OrthographicCamera) viewport.getCamera();

        float halfW = viewport.getWorldWidth() / 2;
        float halfH = viewport.getWorldHeight() / 2;
        float camX = student.getCentre().x;
        float camY = student.getCentre().y;

        camera.position.set(
            MathUtils.clamp(camX, halfW, gameMap.getWidth() - halfW),
            MathUtils.clamp(camY, halfH, gameMap.getHeight() - halfH),
            0
        );

        camera.update();
        gameMap.render(camera);

        // draw the see through hidden event glow on top of the map
        shape.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeType.Filled);
        hiddenEventManager.drawGlows(shape);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

            // 0. draw items on the ground
            for (Item item : groundItems) {
                item.draw(spriteBatch);
            }

            // 1. draw student
            student.draw(spriteBatch);

            // 2. draw geese + boss goose when boss is on
            gooseManager.draw(spriteBatch);
            hiddenEventManager.draw(spriteBatch);

            // 3. draw projectiles
            for (Projectile projectile : projectiles) {
                // the item grows and then shrinks in the air,
                // it looks like it is thrown in an arc
                float t = projectile.lifetime / projectile.data.projectileLifetime;
                projectile.getSprite().setAlpha(0.8f);
                projectile.getSprite().setScale(
                    0.5f + 1.1f * (t) * (1.0f - t)
                );
                projectile.draw(spriteBatch);
            }
        spriteBatch.end();

        drawAimMarker(camera);
        drawEventHud();
        drawInventory();

        if (DebugManager.debugMode) DebugManager.tick(this, hiddenEventManager, gameMap.getWalls());
    }

    /**
     * Draws the aiming markers displayed when holding right click
     * @param camera the camera to set the marker positioning
     */
    private void drawAimMarker(OrthographicCamera camera) {
        if (!isRunning || !studentController.isAiming() || !student.getLandingPoint(aimPoint)) {
            return;
        }

        Item item = student.getSelectedItem();
        boolean scary = item.data.gooseScareRadius > 0.0f;
        Color colour = scary ? Color.RED : Color.YELLOW;

        float pulse = 5.0f + 1.5f * MathUtils.sin(elapsedTime * 6.0f);

        Vector2 start = student.getCentre();
        int dots = (int) (start.dst(aimPoint) / AIM_DOT_GAP);

        shape.setProjectionMatrix(camera.combined);

        shape.begin(ShapeType.Filled);
        shape.setColor(colour);
        for (int i = 1; i < dots; i++) {
            float t = (float) i / dots;
            float x = start.x + (aimPoint.x - start.x) * t;
            float y = start.y + (aimPoint.y - start.y) * t;
            shape.circle(x, y, 1.0f);
        }
        shape.circle(aimPoint.x, aimPoint.y, 1.5f);
        shape.end();

        shape.begin(ShapeType.Line);
        shape.setColor(colour);
        shape.circle(aimPoint.x, aimPoint.y, pulse);
        shape.end();
    }

    /**
     * Part of rendering that draws inventory items to screen
     */
    private void drawInventory() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        hudMatrix.setToOrtho2D(0, 0, screenW, screenH);

        // the game viewport is still active, switch back to the
        // full window before drawing the HUD
        Gdx.gl.glViewport(0, 0, (int) screenW, (int) screenH);
        spriteBatch.setProjectionMatrix(hudMatrix);
        spriteBatch.begin();
        for (int i = 0; i < Student.MAX_INVENTORY_SIZE; i++) {
            if (student.getItem(i) == null) continue;
            student.getItem(i).getSprite().setCenter(
                50.0f + 35.0f * i,
                50.0f
            );

            student.getItem(i).getSprite().setScale(3.0f);

            if (student.getSelectedSlot() == i) {
                student.getItem(i).getSprite().setScale(4.0f);
            }

            student.getItem(i).getSprite().draw(spriteBatch);
        }
        spriteBatch.end();
    }

    /**
     * Part of rendering that puts events onto the screen
     */
    private void drawEventHud() {
        String message = hiddenEventManager.getMessage();
        String bossStatus = hiddenEventManager.getBossStatus();
        String waveMessage = waveManager.getMessage();
        if (message.isEmpty() && bossStatus.isEmpty() && waveMessage.isEmpty()) return;

        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        hudMatrix.setToOrtho2D(0, 0, screenW, screenH);


        Gdx.gl.glViewport(0, 0, (int) screenW, (int) screenH);
        spriteBatch.setProjectionMatrix(hudMatrix);
        spriteBatch.begin();

            float y = screenH - 70.0f;

            if (!waveMessage.isEmpty()) {
                hudLayout.setText(hudFont, waveMessage);
                hudFont.draw(spriteBatch, hudLayout, (screenW - hudLayout.width) / 2.0f, y);
                y -= hudLayout.height + 12.0f;
            }

            if (!message.isEmpty()) {
                hudLayout.setText(hudFont, message);
                hudFont.draw(spriteBatch, hudLayout, (screenW - hudLayout.width) / 2.0f, y);
                y -= hudLayout.height + 12.0f;
            }

            if (!bossStatus.isEmpty()) {
                hudLayout.setText(hudFont, bossStatus);
                hudFont.draw(spriteBatch, hudLayout, (screenW - hudLayout.width) / 2.0f, y);
            }

        spriteBatch.end();
    }

    /**
     * Pauses game
     */
    public void pause() {
        gooseManager.pauseSounds();
    }

    /**
     * Resumes game
     */
    public void resume() {
        gooseManager.resumeSounds();
    }

    /**
     * Stops game
     */
    public void stop() {
        gooseManager.stopSounds();
    }

    /**
     * Disposes of memory it no longer needs
     */
    public void dispose() {
        hiddenEventManager.dispose();
        hudFont.dispose();
        // shape.dispose();
    }
}
