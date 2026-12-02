package io.mapjhak.goosepatrol.screens;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.SfxMusic;
import io.mapjhak.goosepatrol.managers.GameManager;
import com.badlogic.gdx.math.Vector2;


/**
 * Screen displayed during the main loop of the game.
 * Manages UI, pause, game loop ticking and audio playback
 * leaves core gameplay logic to {@link io.mapjhak.goosepatrol.managers.GameManager}
 */
public class GameScreen extends ScreenAdapter{

    /** Group containing UI elements for the pause menu. */
    Group pauseMenu;

    /** The manager responsible for updating game state, logic and rendering game entities. */
    GameManager gameManager;

    /** UI Element displaying the time remaining. */
    Label timerLabel;
    /** UI Element displaying the number of items used by the player. */
    Label itemsLabel;
    /** UI Element displaying the number of  {@link io.mapjhak.goosepatrol.components.HiddenEvent} triggered out of the number available. */
    Label eventsLabel;

    /** Progress bar representing the student's current sanity level */
    ProgressBar bar;

    /** Constructs a new {@link GameScreen} and initialises a new {@link GameManager}
     *
     * @param game The Main game instance, used for screen transitions.
     */
    public GameScreen(Main game){
        super(game);
        pauseMenu = new Group();
        gameManager = new GameManager();
    }

    /** Constructs a new {@link GameScreen} using an existing {@link GameManager}
     *
     * @param game          The Main game instance, used for screen transitions.
     * @param gameManager   The existing {@link GameScreen}
     */
    public GameScreen(Main game, GameManager gameManager){
        super(game);
        pauseMenu = new Group();
        this.gameManager = gameManager;
    }

    /**
     * Called when this screen becomes the current screen of the game.
     * Initialises the UI stage including stage UI, timers, sanity bar, buttons, pause menu,
     * sets up input processing and music.
     */
    @Override
    public void show() {
        super.show();
        gameManager.startGame();
        SfxMusic.gameMusic.setVolume(0.5f);
        SfxMusic.gameMusic.setLooping(true);

        timerLabel = new Label("Time: 05:00", skin);
        timerLabel.setPosition(stage.getWidth() /2, stage.getHeight()-50);
        stage.addActor(timerLabel);

        itemsLabel = new Label("", skin);
        itemsLabel.setPosition(20, 755);
        stage.addActor(itemsLabel);

        eventsLabel = new Label("", skin);
        eventsLabel.setPosition(20, 730);
        stage.addActor(eventsLabel);

        updateCounters();

        //Sanity bar
        //0 to max sanity and appears upper left of the screen
        bar = new ProgressBar(0, gameManager.getStudent().getMaxSanity(), 0.5f, false, skin);
        bar.setPosition(20, 790);
        bar.setSize(200, bar.getPrefHeight());
        stage.addActor(bar);

        TextButton pauseButton = new TextButton("||", skin);
        pauseButton.setSize(40, 40);
        pauseButton.setPosition(stage.getWidth()-65, stage.getHeight()-65);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                gameManager.toggleRunning();
                if (gameManager.isRunning()) {
                    SfxMusic.gameMusic.play();
                }
                else {
                    SfxMusic.gameMusic.pause();
                }
            }
        });
        stage.addActor(pauseButton);

        TextButton settingsButton = new TextButton("Settings", skin);
        settingsButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        settingsButton.setPosition(
            20,
            stage.getHeight() - 20 - BUTTON_HEIGHT
        );
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game, gameManager));
            }
        });
        pauseMenu.addActor(settingsButton);

        TextButton restartButton = new TextButton("Restart", skin);
        restartButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        restartButton.setPosition(
            40 + BUTTON_WIDTH,
            stage.getHeight() - 20 - BUTTON_HEIGHT
        );
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
                SfxMusic.gameMusic.stop();
                SfxMusic.gameMusic.play();
                SfxMusic.gameMusic.pause();
            }
        });
        pauseMenu.addActor(restartButton);

        TextButton quitButton = new TextButton("Quit", skin);
        quitButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        quitButton.setPosition(
            60 + BUTTON_WIDTH*2,
            stage.getHeight() - 20 - BUTTON_HEIGHT
        );
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.gameMusic.stop();
                gameManager.stop();
                game.setScreen(new TitleScreen(game));
            }
        });
        pauseMenu.addActor(quitButton);

        pauseMenu.setVisible(false);
        stage.addActor(pauseMenu);

        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    gameManager.toggleRunning();
                }
                if (gameManager.isRunning()) SfxMusic.gameMusic.play();
                else SfxMusic.gameMusic.pause();
                return false;
            }
        });

        Gdx.input.setInputProcessor(stage);
    }

    /**
     * Renders the game screen.
     * Handles game over transition, UI updates and pause menu,
     * leaves ticks and drawing to the {@link GameManager}*/
    @Override
    public void render(float delta) {

        if (gameManager.gameOver()) {
            gameManager.stop();
            SfxMusic.gameMusic.stop();
            game.setScreen(new EndScreen(game, gameManager));
            return;
        }

        delta = Math.min(delta, 1f / 30f);
        if (gameManager.isRunning()) {
            Vector2 mouse = stage.screenToStageCoordinates(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            gameManager.setMouseOverUi(stage.hit(mouse.x, mouse.y, true) != null);
            gameManager.tick(delta);
        }
            float remainingTime = gameManager.getRemainingTime();
            int minutes = (int) remainingTime / 60;
            int seconds = (int) remainingTime % 60;
            timerLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
            bar.setValue(gameManager.getStudent().getSanity());
            updateCounters();

        pauseMenu.setVisible(!gameManager.isRunning());
        gameManager.render();
        // bringing back the UI after game is rendered
        stage.getViewport().apply();
        super.render(delta);

    }

    /**
     * Updates text labels displaying current count of items used and events triggered
     */
    private void updateCounters() {
        itemsLabel.setText("Items used: " + gameManager.getItemsUsed());
        eventsLabel.setText("Events found: " + gameManager.getEventsTriggered() + "/" + gameManager.getEventCount());
    }

    /**
     * Called when application is resized, updates viewport of the {@link GameManager}
     * @param width     New width in pixels
     * @param height    New height in pixels
     */
    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        super.resize(width, height);
        gameManager.viewport.update(width, height, true);
    }

    /**
     * Called when the application is minimised, pauses music
     */
    @Override
    public void pause() {
        super.pause();
        SfxMusic.gameMusic.pause();
    }

    /**
     * Called when the application is refocused, resumes music
     */
    @Override
    public void resume() {
        super.resume();
        SfxMusic.gameMusic.play();
    }
}
