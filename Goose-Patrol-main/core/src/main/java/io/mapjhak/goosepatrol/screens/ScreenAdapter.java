package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.mapjhak.goosepatrol.Main;

/** Top Level Screen class that implements LibGDX's {@link Screen} interface.
 * Used as a base class so we don't need to implement the empty functions in
 * all other screens. Provides standard UI {@link Stage}, a {@link Skin} shared
 * across all screens, and a fixed virtual viewport for consistent scaling
 *
 * Extend this class when adding new screens
 */
public class ScreenAdapter implements Screen {

    /** Main game class to handle screen transitions and game state */
    final Main game;
    /** Standardised width for buttons across all screens */
    int BUTTON_WIDTH = 150;
    /** Standardised height for buttons across all screens */
    int BUTTON_HEIGHT = 50;

    // the menus are layed out for a 1200x900 window same as the launcher
    // FitViewport scales that to the size
    /** Virtual width for the UI  */
    static final float UI_WIDTH = 1200f;
    /** Virtual height for the UI */
    static final float UI_HEIGHT = 900f;

    /** The Scene2D stage used for managing and drawing UI actors. */
    Stage stage;
    /** The Scene2D Skin containing textures, fonts and styles */
    Skin skin;

    /**
     * Constructs a new screen adapter
     * @param game The main game instance
     */
    public ScreenAdapter(Main game) {
        this.game = game;
    }

    /**
     * Called when this screen becomes the current screen for the game.
     * Initializes the UI {@link Stage} with a {@link FitViewport}, sets the input processor,
     * and loads the default UI {@link Skin} with linear texture filtering for smooth fonts.
     */
    @Override
    public void show() {
        // Prepare your screen here.
        stage = new Stage(new FitViewport(UI_WIDTH, UI_HEIGHT));
        Gdx.input.setInputProcessor(stage);
        skin = new Skin(Gdx.files.internal("goose-skin/skin.json"));
        // smooths the font when the window is stretched bigger, otherwise the edges go jagged
        skin.getFont("LilitaOne20px").getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    /**
     * Renders the screen and updates the UI stage.
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        // with a big lag spike, a delta time of say 1s would break animations, set the max delta to 1/30s
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));

        stage.draw();
    }
    /**
     * Called when the application is resized.
     * Updates the stage's viewport to ensure UI elements scale correctly and
     * click coordinates remain accurate (cause they didn't for the longest time).
     *
     * @param width  The new width of the window in pixels.
     * @param height The new height of the window in pixels.
     */
    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
        // without this the stage keeps the old window size, so clicks get mapped to the wrong place and buttons stop working
        stage.getViewport().update(width, height, true);
    }

    /**
     * Invoked when your application is unfocused
     */
    @Override
    public void pause() {
    }

    /**
     * Invoked when the application is refocused
     */
    @Override
    public void resume() {
    }

    /**
     * Called when this screen is no longer the current screen for the game.
     * Clears the active input processor to stop hidden screens  intercepting inputs.
     */
    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Disposes of all resources allocated by this screen, such as the UI stage and skin.
     * Should be called when the screen is permanently destroyed.
     */
    @Override
    public void dispose() {
        // Destroy screen's assets here.
        stage.dispose();
        skin.dispose();
    }
}
