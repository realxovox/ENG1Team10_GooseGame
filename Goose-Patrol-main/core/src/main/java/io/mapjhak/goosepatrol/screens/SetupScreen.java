package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.Main;

import io.mapjhak.goosepatrol.components.MapSettings;
import io.mapjhak.goosepatrol.managers.DebugManager;

/**
 * The Setup screen for the game where the user selects difficulty and day/night mode
 * Also shows the tutorial infographic
 */
public class SetupScreen extends ScreenAdapter{

    /** Group containing difficulty selection buttons */
    Group difficultyMenu;

    /** The texture loaded for the tutorial graphic */
    private Texture tutorialTexture;

    /** The UI image actor used to display the tutorial graphic on stage */
    private Image tutorialImage;

    /**
     * Constructs the setup screen.
     * @param game  The Main game instance, used for screen transitions
     */
    public SetupScreen(final Main game) {
        super(game);
        difficultyMenu = new Group();
    }

    /**
     * Called when this screen becomes the current screen of the application.
     * Initialises the UI stage: tutorial graphic, difficulty buttons, day/night
     * toggle and the main 'play' button.
     */
    @Override
    public void show() {
        super.show();

        tutorialTexture = new Texture(Gdx.files.internal("intro-screen-krita.png"));

        TextButton playButton = new TextButton("Play", skin);
        playButton.setSize(BUTTON_WIDTH * 1.5f, BUTTON_HEIGHT * 1.5f);
        playButton.setPosition(
            (stage.getWidth() - BUTTON_WIDTH * 1.5f) / 2f,
            (stage.getHeight() - BUTTON_HEIGHT * 1.5f)/ 2f - 300
        );
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playButton);

        final TextButton lightDarkButton = new TextButton("Day", skin);
        lightDarkButton.setSize(BUTTON_WIDTH,BUTTON_HEIGHT);
        lightDarkButton.setPosition(

            (stage.getWidth() - BUTTON_WIDTH) / 2f,
            (stage.getHeight() - BUTTON_HEIGHT) / 2f - 100 - BUTTON_HEIGHT - 20

        );

        if (MapSettings.nightMode) {

            lightDarkButton.setText("Night") ;
        }

        lightDarkButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event,float x , float y) {
                if (MapSettings.nightMode) {
                    MapSettings.nightMode=false;
                    lightDarkButton.setText("Day");

                }else{
                    MapSettings.nightMode = true;
                    lightDarkButton.setText("Night");
                }
            }

        });
        stage.addActor(lightDarkButton);
        TextButton beginnerButton = new TextButton("Beginner", skin);
        beginnerButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        beginnerButton.setPosition(0, 0);
        beginnerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (DebugManager.debugMode) System.out.println("Set difficulty to Beginner");
            }
        });
        difficultyMenu.addActor(beginnerButton);

        TextButton normalButton = new TextButton("Normal \n (N/A) ", skin);
        normalButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        normalButton.setPosition(BUTTON_WIDTH + 20, 0);
        normalButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (DebugManager.debugMode) System.out.println("Set difficulty to Normal");
            }
        });
        difficultyMenu.addActor(normalButton);

        TextButton ExpertButton = new TextButton("Expert \n (N/A)", skin);
        ExpertButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        ExpertButton.setPosition(2*BUTTON_WIDTH+40, 0);
        ExpertButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (DebugManager.debugMode) System.out.println("Set difficulty to Expert");
            }
        });
        difficultyMenu.addActor(ExpertButton);

        difficultyMenu.setPosition(
            stage.getWidth()/2f-1.5f*BUTTON_WIDTH-20,
            stage.getHeight()/2f - 60.0f
        );
        stage.addActor(difficultyMenu);

        tutorialImage = new Image(tutorialTexture);
        tutorialImage.setPosition(200.0f, 520.0f);
        tutorialImage.setScale(2.0f);
        stage.addActor(tutorialImage);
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

    /**
     * Cleans up resources used by this screen.
     */
    @Override
    public void dispose() {
        tutorialTexture.dispose();
        super.dispose();
    }
}
