package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.managers.DebugManager;
import io.mapjhak.goosepatrol.managers.GameManager;

/**
 * Screen displayed at the end of the game.
 * Shows the player's items used and score and gives the option to
 * Play again or return to the main menu.
 */
public class EndScreen extends ScreenAdapter {

    /**
     * {@link io.mapjhak.goosepatrol.managers.GooseManager} to extract the data from.
     */
    GameManager gameManager;


    /**
     * Constructs the End Screen
     *
     * @param game          The {@link io.mapjhak.goosepatrol.Main} instance, used for screen transitions
     * @param gameManager   The {@link io.mapjhak.goosepatrol.managers.GooseManager} with all the data to show
     */
    public EndScreen(Main game, GameManager gameManager) {
        super(game);
        this.gameManager = gameManager;
    }

    /**
     * Called when this screen becomes the current screen of the game.
     * Initialises the UI stage including game over message, game stats and nav buttons
     */
    @Override
    public void show() {
        super.show();

        if (DebugManager.debugMode) {
            System.out.println("Items used: " + gameManager.getItemsUsed());
            System.out.println("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD));
            System.out.println("Rubber chickens used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN));
            System.out.println("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount());
            System.out.println("Event score: " + gameManager.getEventScore());
        }

        Label.LabelStyle titleStyle = new Label.LabelStyle(skin.getFont("LilitaOne32px"), Color.WHITE);
        Label titleLabel = new Label(gameManager.getEndMessage(), titleStyle);
        titleLabel.setPosition((stage.getWidth() - titleLabel.getWidth()) / 2f, 650);
        stage.addActor(titleLabel);

        addCentredLabel("Items used: " + gameManager.getItemsUsed(), 560);
        addCentredLabel("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD), 520);
        addCentredLabel("Rubber chickens used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN), 480);
        addCentredLabel("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount(), 440);
        addCentredLabel("Event score: " + gameManager.getEventScore(), 400);

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playAgainButton.setPosition(stage.getWidth() / 2f - BUTTON_WIDTH - 10, 280);
        playAgainButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playAgainButton);

        TextButton menuButton = new TextButton("Main Menu", skin);
        menuButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        menuButton.setPosition(stage.getWidth() / 2f + 10, 280);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new TitleScreen(game));
            }
        });
        stage.addActor(menuButton);
    }

    /**
     * Helper Method to add a horizontally centred label
     * @param text  The Text to display.
     * @param y     The y-cord of the label.
     */
    private void addCentredLabel(String text, float y) {
        Label label = new Label(text, skin);
        label.setPosition((stage.getWidth() - label.getWidth()) / 2f, y);
        stage.addActor(label);
    }

    /**
     * Renders the screen.
     * Clears the background to black before rendering ui
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        super.render(delta);
    }
}
