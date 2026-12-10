package com.dsavisualizer.controller;

import com.dsavisualizer.visualization.ResponsiveGrid;
import com.dsavisualizer.visualization.StatusLabel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/**
 * Shared page layout and helpers for the Stack, Queue and Linked List pages:
 * a controls card, the visualizer, and an info card with status and elements.
 * It also centralises error handling so every page reports problems the same way.
 */
public abstract class AbstractStructureController {

    protected final StatusLabel status = new StatusLabel();
    protected final Label elementsLabel = new Label();
    protected final Label detailsLabel = new Label();

    private final VBox content = new VBox(16);
    private final ScrollPane view = new ScrollPane(content);

    protected AbstractStructureController() {
        elementsLabel.getStyleClass().add("elements-line");
        elementsLabel.setWrapText(true);
        detailsLabel.getStyleClass().add("card-text");
        detailsLabel.setWrapText(true);
        content.setPadding(new Insets(24));
        view.setFitToWidth(true);
        view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }

    public Node getView() {
        return view;
    }

    /**
     * Subclasses call this once, at the end of their constructor. Page order:
     * control cards, the visualization, then the status and results.
     */
    protected final void assemble(Node controls, Node visualizer) {
        content.getChildren().addAll(controls, card("Visualization", visualizer), buildInfoCard());
    }

    /** Adds one more block (card, visualizer, ...) to the bottom of the page. */
    protected final void addSection(Node node) {
        content.getChildren().add(node);
    }

    /** A titled card containing the given nodes. */
    protected final VBox card(String title, Node... nodes) {
        Label heading = new Label(title);
        heading.getStyleClass().add("card-title");
        VBox card = new VBox(10, heading);
        card.getChildren().addAll(nodes);
        card.getStyleClass().add("card");
        return card;
    }

    /** "About this data structure" card: a short explanation and a list of operations with their time complexity. */
    protected final void addLearningCard(String title, String intro, String... points) {
        Label introLabel = new Label(intro);
        introLabel.getStyleClass().add("card-text");
        introLabel.setWrapText(true);
        VBox learning = card(title, introLabel);
        for (String point : points) {
            Label line = new Label("\u2022  " + point);
            line.getStyleClass().add("card-text");
            line.setWrapText(true);
            learning.getChildren().add(line);
        }
        addSection(learning);
    }

    protected static String arrowText(java.util.List<Integer> values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            builder.append(i == 0 ? "" : " \u2192 ").append(values.get(i));
        }
        return builder.toString();
    }

    /** Card with the status message, the elements line and the details line. */
    protected final VBox buildInfoCard() {
        return card("Status and results", status, elementsLabel, detailsLabel);
    }

    // ---------- layout kit: numbered step cards, labelled fields, uniform button rows ----------

    /** Every button in a button row is at least this wide, so rows look the same on every page. */
    protected static final double BUTTON_MIN_WIDTH = 124;

    /**
     * A card for one logical step: a numbered badge (null = no badge), a title, a short hint, then the content.
     */
    protected final VBox stepCard(String stepNumber, String title, String subtitle, Node... body) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        titleLabel.setWrapText(true);
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        if (stepNumber != null) {
            Label badge = new Label(stepNumber);
            badge.getStyleClass().add("step-badge");
            badge.setAlignment(Pos.CENTER);
            badge.setMinSize(26, 26);
            badge.setPrefSize(26, 26);
            badge.setMaxSize(26, 26);
            header.getChildren().add(badge);
        }
        header.getChildren().add(titleLabel);

        VBox card = new VBox(12, header);
        if (subtitle != null && !subtitle.isBlank()) {
            Label subtitleLabel = new Label(subtitle);
            subtitleLabel.getStyleClass().add("card-subtitle");
            subtitleLabel.setWrapText(true);
            card.getChildren().add(subtitleLabel);
        }
        card.getChildren().addAll(body);
        card.getStyleClass().add("card");
        return card;
    }

    /** A small bold label above an input field; the field fills the width. */
    protected final VBox fieldGroup(String label, TextField field) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        labelNode.setWrapText(true);
        field.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, labelNode, field);
    }

    /** A labelled input field with its own action button on the same line. */
    protected final VBox inputRow(String label, TextField field, Button button) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        labelNode.setWrapText(true);
        field.setMinWidth(60);
        field.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(field, Priority.ALWAYS);
        button.setMinWidth(BUTTON_MIN_WIDTH);
        HBox row = new HBox(8, field, button);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(4, labelNode, row);
    }

    /** Buttons of the same size that wrap onto a new line when the card is narrow. */
    protected final TilePane buttonRow(Button... buttons) {
        TilePane row = new TilePane(8, 8);
        for (Button button : buttons) {
            button.setMinWidth(BUTTON_MIN_WIDTH);
            button.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().add(button);
        }
        return row;
    }

    /** Control cards: 1, 2 or 3 columns depending on the window width, equal heights per row. */
    protected final ResponsiveGrid cardGrid(Node... cards) {
        ResponsiveGrid grid = new ResponsiveGrid(320, 16, true);
        grid.getChildren().addAll(cards);
        return grid;
    }

    /** Explanation panels side by side when there is room, stacked otherwise; each keeps its own height. */
    protected final ResponsiveGrid explainGrid(Node... panels) {
        ResponsiveGrid grid = new ResponsiveGrid(320, 16, false);
        grid.getChildren().addAll(panels);
        return grid;
    }

    protected final TextField inputField(String prompt, double width) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(width);
        return field;
    }

    protected final Button primaryButton(String text, Runnable action) {
        return button(text, "action-button", action);
    }

    protected final Button secondaryButton(String text, Runnable action) {
        return button(text, "secondary-button", action);
    }

    protected final Button dangerButton(String text, Runnable action) {
        return button(text, "danger-button", action);
    }

    private Button button(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(e -> action.run());
        return button;
    }

    protected final Label hint(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("card-text");
        label.setWrapText(true);
        return label;
    }

    protected final void run(Runnable operation) {
        run(operation, () -> { });
    }

    /**
     * Runs an operation and turns exceptions into status messages.
     * IllegalArgumentException = bad user input.
     * IllegalStateException = empty / full structure (onStateError, e.g. a shake animation, also runs).
     */
    protected final void run(Runnable operation, Runnable onStateError) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            status.error(ex.getMessage());
        } catch (IllegalStateException ex) {
            status.error(ex.getMessage());
            onStateError.run();
        }
    }

    protected static String stateText(boolean empty, boolean full) {
        if (empty) {
            return "empty";
        }
        return full ? "full" : "has free space";
    }
}
