package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.util.ControlUtils;
import javafx.beans.property.Property;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.util.Collection;
import java.util.Hashtable;
import java.util.Map;
import java.util.function.Supplier;

public abstract class EntityFormDialog<T> extends Dialog<T> {
    protected static final ButtonType CANCEL_BUTTON_TYPE = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);

    protected final Map<String, Pair<Label, Control>> fields; // { ‹field name›: (‹Label›, ‹TextField›) }

    protected final GridPane grid;
    protected int nFields = 0;

    protected EntityFormDialog(String title, String header, ButtonType[] buttonTypes) {
        fields = new Hashtable<>();

        setTitle(title);
        setHeaderText(header);

        grid = new GridPane();
        Styles.setGridPadding(grid, Styles.PADDING, Styles.PADDING);

        DialogPane dialogPane = getDialogPane();
        dialogPane.getStylesheets().add(Styles.STYLESHEET);
        dialogPane.setContent(grid);
        dialogPane.getButtonTypes().addAll(buttonTypes);
    }

    /**
     * Enable/disable Nodes in {@code buttons} based on {@code isValidSupp}
     *
     * @param buttons Nodes to be enabled/disabled
     */
    protected void setButtonEnabling(Collection<Button> buttons, Collection<Property<?>> properties,
                                     Supplier<Boolean> isValidSupp) {
        ControlUtils.setAllButtonsDisable(buttons, !isValidSupp.get());
        for (Property<?> prop : properties) {
            prop.addListener((a, b, c) ->
                    ControlUtils.setAllButtonsDisable(buttons, !isValidSupp.get()));
        }
    }

    protected Button lookupButton(ButtonType type) {
        return (Button) getDialogPane().lookupButton(type);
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

    @SafeVarargs
    protected final void addFields(Pair<String, Control>... pairs) {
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
