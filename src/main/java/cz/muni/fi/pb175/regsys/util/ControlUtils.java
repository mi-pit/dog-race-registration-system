package cz.muni.fi.pb175.regsys.util;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

public abstract class ControlUtils {
    public static void setAllButtonsDisable(Iterable<Button> buttons, boolean disable) {
        buttons.forEach(button -> button.setDisable(disable));
    }

    public static DatePicker getFormDatePicker(String prompt) {
        DatePicker dp = new DatePicker();
        dp.setEditable(false);
        dp.setPromptText(prompt);

        return dp;
    }

    public static <T extends Enum<T>> ComboBox<T> getComboBox(String prompt, T[] values) {
        ComboBox<T> sizeComboBox = new ComboBox<>();
        sizeComboBox.getItems().addAll(values);
        sizeComboBox.setPromptText(prompt);

        return sizeComboBox;
    }
}
