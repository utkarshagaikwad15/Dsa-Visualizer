package com.dsavisualizer.controller;

import com.dsavisualizer.algorithms.AlgorithmStep;
import com.dsavisualizer.animation.AnimationController.State;
import com.dsavisualizer.animation.AnimationController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Shared base of the Sorting and Searching pages: the playback control panel
 * (Play / Pause / Resume / Replay / Previous / Next / Reset / Speed) wired to an AnimationController.
 */
public abstract class AbstractAlgorithmController extends AbstractStructureController {

    protected final AnimationController player = new AnimationController(this::handleStep, this::handleInitial);

    private final Button playButton = primaryButton("Play", player::play);
    private final Button pauseButton = secondaryButton("Pause", player::pause);
    private final Button previousButton = secondaryButton("\u25C0 Previous", player::previous);
    private final Button nextButton = secondaryButton("Next step \u25B6", player::next);
    private final Button resetButton = dangerButton("Reset", player::reset);
    private final Slider speedSlider = new Slider(0.25, 8, 2);
    private final Label speedLabel = new Label();
    private final Label progressLabel = new Label();

    // The player calls these two. They run the page's own drawing code and then ALWAYS refresh the buttons,
    // so the controls are correct right after steps are loaded, after Reset, and after every step.
    private void handleStep(AlgorithmStep step) {
        onStep(step);
        refreshButtons();
    }

    private void handleInitial() {
        onInitial();
        refreshButtons();
    }

    /** Draw this step (never null). */
    protected abstract void onStep(AlgorithmStep step);

    /** Go back to the starting picture, before step 1. */
    protected abstract void onInitial();

    /** Playback card; stepNumber is the badge shown on the card (e.g. "3"). */
    protected final VBox buildPlaybackCard(String stepNumber) {
        speedSlider.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(speedSlider, Priority.ALWAYS);
        speedLabel.setMinWidth(110);
        speedLabel.getStyleClass().add("card-text");
        progressLabel.getStyleClass().add("card-text");
        speedSlider.valueProperty().addListener((obs, oldValue, newValue) -> applySpeed(newValue.doubleValue()));
        applySpeed(speedSlider.getValue());

        player.stateProperty().addListener((obs, oldState, newState) -> refreshButtons());
        player.positionProperty().addListener((obs, oldValue, newValue) -> refreshButtons());
        refreshButtons();

        HBox speedBox = new HBox(10, speedLabel, speedSlider);
        speedBox.setAlignment(Pos.CENTER_LEFT);
        return stepCard(stepNumber, "Playback controls", "Run the algorithm automatically, or move through it one step at a time.",
                buttonRow(playButton, pauseButton, previousButton, nextButton, resetButton),
                speedBox,
                progressLabel);
    }

    /** Coloured squares with a text, e.g. legend("bar-compare", "Comparing", "bar-sorted", "Sorted"). A style entry may hold several classes separated by spaces. */
    protected final FlowPane legend(String... styleClassAndText) {
        FlowPane legend = new FlowPane(18, 6);
        legend.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i + 1 < styleClassAndText.length; i += 2) {
            Label swatch = new Label();
            swatch.setMinSize(14, 14);
            swatch.setPrefSize(14, 14);
            swatch.setMaxSize(14, 14);
            swatch.getStyleClass().addAll(styleClassAndText[i].split(" "));
            Label text = new Label(styleClassAndText[i + 1]);
            text.getStyleClass().add("card-text");
            HBox item = new HBox(6, swatch, text);
            item.setAlignment(Pos.CENTER_LEFT);
            legend.getChildren().add(item);
        }
        return legend;
    }

    protected static String shortComplexity(String text) {
        int dash = text.indexOf(" - ");
        return dash > 0 ? text.substring(0, dash) : text;
    }

    private void applySpeed(double value) {
        player.setSpeed(value);
        speedLabel.setText(String.format("Speed: %.2f\u00d7", value));
    }

    private void refreshButtons() {
        State state = player.getState();
        boolean hasSteps = player.hasSteps();
        playButton.setText(switch (state) {
            case PAUSED -> "Resume";
            case FINISHED -> "Replay";
            default -> "Play";
        });
        playButton.setDisable(!hasSteps || state == State.PLAYING);
        pauseButton.setDisable(state != State.PLAYING);
        previousButton.setDisable(!hasSteps || player.getPosition() == 0);
        nextButton.setDisable(!hasSteps || state == State.FINISHED);
        resetButton.setDisable(!hasSteps || (state == State.IDLE && player.getPosition() == 0));
        progressLabel.setText(hasSteps ? "Step " + player.getPosition() + " / " + player.getStepCount() : "No steps yet");
    }
}
