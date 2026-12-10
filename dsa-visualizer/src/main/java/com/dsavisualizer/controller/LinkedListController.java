package com.dsavisualizer.controller;

import com.dsavisualizer.model.LinkedListModel;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.visualization.LinkedListVisualizer;
import com.dsavisualizer.visualization.ResponsiveGrid;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.util.List;

/** Linked list page: insert, delete, search and display, each with an animation. */
public class LinkedListController extends AbstractStructureController {

    private final LinkedListModel model = new LinkedListModel();
    private final LinkedListVisualizer visualizer = new LinkedListVisualizer();
    private final TextField valueField = inputField("Value (-999 to 999)", 170);
    private final TextField positionField = inputField("Position (0, 1, 2 ...)", 170);

    public LinkedListController() {
        valueField.setOnAction(e -> insertAtEnd());

        ResponsiveGrid controls = cardGrid(
                stepCard("1", "Enter value and position", "Type what the operations below should use.",
                        fieldGroup("Value", valueField),
                        fieldGroup("Position (0 = first node)", positionField)),
                stepCard("2", "Insert", "Add a new node to the list.",
                        buttonRow(primaryButton("At beginning", this::insertAtBeginning),
                                primaryButton("At end", this::insertAtEnd),
                                primaryButton("At position", this::insertAtPosition))),
                stepCard("3", "Delete", "Remove a node from the list.",
                        buttonRow(primaryButton("From beginning", this::deleteFromBeginning),
                                primaryButton("From end", this::deleteFromEnd),
                                primaryButton("At position", this::deleteAtPosition))),
                stepCard("4", "Search and display", "Find a value, or walk through the whole list.",
                        buttonRow(secondaryButton("Search value", this::search),
                                secondaryButton("Display (traverse)", this::display),
                                dangerButton("Clear", this::clear))));
        assemble(controls, visualizer);

        visualizer.show(model.toList());
        addLearningCard("About the Singly Linked List",
                "A singly linked list stores values in nodes; each node points to the next one. The list is reached through HEAD.",
                "Insert at beginning: O(1)",
                "Insert at end: O(n) - this list has no tail pointer, so it walks to the last node",
                "Insert or delete at a position: O(n) - walk to that position first",
                "Delete from beginning: O(1)", "Delete from end: O(n)",
                "Search and access by position: O(n)",
                "Space: O(n); every node also stores one pointer");
        status.info("The list is empty. Type a value and choose an insert operation.");
        refreshInfo();
    }

    private void insertAtBeginning() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            ensureRoom();
            model.insertAtBeginning(value);
            visualizer.animateInsert(model.toList(), 0);
            inserted(value, 0);
        }, visualizer::shake);
    }

    private void insertAtEnd() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            ensureRoom();
            model.insertAtEnd(value);
            visualizer.animateInsert(model.toList(), model.size() - 1);
            inserted(value, model.size() - 1);
        }, visualizer::shake);
    }

    private void insertAtPosition() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            int position = InputValidator.parseIndex(positionField.getText());
            ensureRoom();
            model.insertAtPosition(position, value);
            visualizer.animateInsert(model.toList(), position);
            inserted(value, position);
        }, visualizer::shake);
    }

    private void deleteFromBeginning() {
        run(() -> {
            int value = model.deleteAtBeginning();
            visualizer.animateDelete(model.toList(), 0);
            deleted(value, 0);
        }, visualizer::shake);
    }

    private void deleteFromEnd() {
        run(() -> {
            int position = model.size() - 1;
            int value = model.deleteAtEnd();
            visualizer.animateDelete(model.toList(), position);
            deleted(value, position);
        }, visualizer::shake);
    }

    private void deleteAtPosition() {
        run(() -> {
            int position = InputValidator.parseIndex(positionField.getText());
            int value = model.deleteAtPosition(position);
            visualizer.animateDelete(model.toList(), position);
            deleted(value, position);
        }, visualizer::shake);
    }

    private void search() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            if (model.isEmpty()) {
                throw new IllegalStateException("The list is empty: there is nothing to search.");
            }
            List<Integer> path = model.getSearchPath(value);
            int found = model.search(value);
            status.info("Searching for " + value + " ...");
            visualizer.animateVisit(path, found, () -> {
                if (found >= 0) {
                    status.success("Found " + value + " at position " + found + " after "
                            + path.size() + " comparison" + (path.size() == 1 ? "" : "s") + ".");
                } else {
                    status.error(value + " was not found. All " + path.size()
                            + " nodes were compared and the end (NULL) was reached.");
                }
            });
        }, visualizer::shake);
    }

    private void display() {
        run(() -> {
            if (model.isEmpty()) {
                status.info("The list is empty. There is nothing to display.");
                return;
            }
            List<Integer> path = new ArrayList<>();
            for (int i = 0; i < model.size(); i++) {
                path.add(i);
            }
            status.info("Traversing from HEAD to NULL ...");
            visualizer.animateVisit(path, -1,
                    () -> status.success("Traversal complete: " + listText()));
        });
    }

    private void clear() {
        model.clear();
        visualizer.show(model.toList());
        status.info("The list was cleared.");
        refreshInfo();
    }

    private void ensureRoom() {
        if (model.size() >= LinkedListVisualizer.MAX_NODES) {
            throw new IllegalStateException("The visualizer shows at most " + LinkedListVisualizer.MAX_NODES
                    + " nodes. Delete a node before inserting another.");
        }
    }

    private void inserted(int value, int position) {
        status.success("Inserted " + value + " at position " + position + ".");
        valueField.clear();
        refreshInfo();
    }

    private void deleted(int value, int position) {
        status.success("Deleted " + value + " from position " + position + ".");
        refreshInfo();
    }

    private String listText() {
        StringBuilder builder = new StringBuilder();
        for (int value : model.toList()) {
            builder.append(value).append(" \u2192 ");
        }
        return builder.append("NULL").toString();
    }

    private void refreshInfo() {
        elementsLabel.setText("List: " + (model.isEmpty() ? "HEAD \u2192 NULL (empty)" : "HEAD \u2192 " + listText()));
        detailsLabel.setText("Nodes: " + model.size() + " / " + LinkedListVisualizer.MAX_NODES
                + " (visualizer limit)     Positions start at 0.");
    }
}
