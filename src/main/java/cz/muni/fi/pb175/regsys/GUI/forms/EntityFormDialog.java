package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.util.Hashtable;
import java.util.List;
import java.util.Map;

public abstract class EntityFormDialog<T> extends Dialog<T> {
    protected static final ButtonType cancelButtonType = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);

    protected final Map<String, Pair<Label, Control>> fields; // { ‹field name›: (‹Label›, ‹TextField›) }

    protected final GridPane grid;
    protected int nFields = 0;

    /* private Predicate<? super Event> resultVerifier;
     * private Node[] buttons;
     * e -> { ... return bool; }
     * read rv; enable/disable buttons accordingly */

    protected EntityFormDialog(String title, String header, ButtonType[] buttonTypes) {
        fields = new Hashtable<>();

        setTitle(title);
        setHeaderText(header);

        grid = new GridPane();
        Styles.setGridPadding(grid, Styles.PADDING, Styles.PADDING);
        getDialogPane().setContent(grid);

        getDialogPane().getButtonTypes().addAll(buttonTypes);
    }

    /**
     * Enable/disable Nodes in {@code buttons} based on {@code resultVerifier}
     *
     * @param buttons Nodes to be enabled/disabled
     */
    protected void setResultVerifier(Node[] buttons, EventHandler<? super Event> resultVerifier) {
        for (Node button : buttons) {
            button.addEventFilter(ActionEvent.ACTION, resultVerifier);
        }
    }

    /**
     * Adds ({@link Label}, {@link TextField}) pair to the grid
     *
     * @param fieldNames Text of the labels and prompts
     */
    protected void addFields(String... fieldNames) {
        for (String name : fieldNames) {
            Label label = new Label(name + ":");
            grid.add(label, 0, nFields);

            TextField field = new TextField();
            field.setPromptText(name);
            grid.add(field, 1, nFields++);

            fields.put(name, new Pair<>(label, field));
        }
    }

    protected void addFields(List<Pair<String, Control>> pairs) {
        for (var pair : pairs) {
            Label label = new Label(pair.getKey() + ":");
            grid.add(label, 0, nFields);
            grid.add(pair.getValue(), 1, nFields++);
        }
    }

    protected void addFields(TextField... textFields) {
        for (TextField field : textFields) {
            String name = field.getPromptText();
            Label label = new Label(name + ":");
            grid.add(label, 0, nFields);

            grid.add(field, 1, nFields++);

            fields.put(name, new Pair<>(label, field));
        }
    }
}
