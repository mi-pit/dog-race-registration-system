package cz.muni.fi.pb175.regsys.util;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

/**
 * Utility class for common JavaFX control-related operations and creation.
 * Provides helper methods for buttons, date pickers, and combo boxes.
 * This class is not meant to be instantiated.
 */
public abstract class ControlUtils {
    /**
     * Sets the disable state of all buttons in the given collection.
     *
     * @param buttons the iterable collection of buttons to modify
     * @param disable {@code true} to disable all buttons, {@code false} to enable them
     */
    public static void setAllButtonsDisable(Iterable<Button> buttons, boolean disable) {
        buttons.forEach(button -> button.setDisable(disable));
    }

    /**
     * Creates a non-editable (no writing text) {@link DatePicker} with the specified prompt text.
     *
     * @param prompt the prompt text to display inside the date picker
     * @return a new {@link DatePicker} instance with the given prompt and non-editable setting
     */
    public static DatePicker getFormDatePicker(String prompt) {
        DatePicker dp = new DatePicker();
        dp.setEditable(false);
        dp.setPromptText(prompt);

        return dp;
    }

    /**
     * Creates a {@link ComboBox} populated with the specified enum values and prompt text.
     *
     * @param <T> the enum type
     * @param prompt the prompt text to display inside the combo box
     * @param values the array of enum values to add to the combo box
     * @return a new {@link ComboBox} instance containing the given values and prompt text
     */
    public static <T extends Enum<T>> ComboBox<T> getComboBox(String prompt, T[] values) {
        ComboBox<T> sizeComboBox = new ComboBox<>();
        sizeComboBox.getItems().addAll(values);
        sizeComboBox.setPromptText(prompt);

        return sizeComboBox;
    }
}
