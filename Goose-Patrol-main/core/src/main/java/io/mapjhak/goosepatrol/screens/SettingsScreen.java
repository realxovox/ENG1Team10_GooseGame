package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.managers.GameManager;


/**
 * Screen to handle changing settings, can be accessed from multiple places and
 * handles returning to the correct one
 */
public class SettingsScreen extends ScreenAdapter{

    /** The Screen to return to when exiting the menu */
    Screen next;

    // todo i feel like passing the screen classes directly would be better but this works

    /**
     * Constructs a new {@link SettingsScreen} when accessed from the main menu
     * Sets next screen to a new {@link TitleScreen}
     *
     * @param game  The main game instance, used for screen transitions.
     */
    public SettingsScreen (final Main game) {
        super(game);
        next = new TitleScreen(game);
    }

    /**
     * Constructs a new {@link SettingsScreen} when accessed from the pause menu
     * Sets next screen to the current {@link GameScreen}, preserving gamestate.
     * @param game          The main game instance, used for screen transitions.
     * @param gameManager   The active {@link GameManager} with the current sessions state.
     */
    public SettingsScreen (final Main game, GameManager gameManager) {
        super(game);
        next = new GameScreen(game, gameManager);
    }

    /**
     * Called when this screen becomes the current screen of the application.
     * Initialises the stage, including navigation button to return to previous screen
     */
    @Override
    public void show() {
        super.show();

        TextButton backButton = new TextButton("Back", skin);
        backButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        backButton.setPosition(
            (stage.getWidth() - BUTTON_WIDTH) / 2f ,
            (stage.getHeight() - BUTTON_HEIGHT) / 2f
        );

        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(next);
            }
        });
        stage.addActor(backButton);

    }

    /**
     * Render the setting screen, clears background to dark grey before drawing
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render(delta);
    }
}
