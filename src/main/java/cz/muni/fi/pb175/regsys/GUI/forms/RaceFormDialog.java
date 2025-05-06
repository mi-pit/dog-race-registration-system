package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.Util.ControlUtils;
import cz.muni.fi.pb175.regsys.model.Race;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;

public class RaceFormDialog extends EntityFormDialog<Race> {
    private static final ButtonType submitButtonType = new ButtonType("Přidat", ButtonBar.ButtonData.YES);

    public RaceFormDialog() {
        super("Přidat nový závod", "Zadejte údaje",
                new ButtonType[]{submitButtonType, cancelButtonType});

        addFields("Název");
        final TextField nameField = (TextField) fields.get("Název").getValue();

        final String datePickerTitle = "Datum konání";
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText(datePickerTitle); // todo: this for other forms
        datePicker.setEditable(false);
        addFields(List.of(new Pair<>(datePickerTitle, datePicker)));

        Node submitButton = getDialogPane().lookupButton(submitButtonType);
        submitButton.setDisable(true);
        nameField.textProperty().addListener((a, b, c) ->
                updateButtonState(submitButton, nameField, datePicker));
        datePicker.valueProperty().addListener((a, b, c) ->
                updateButtonState(submitButton, nameField, datePicker));

        setResultVerifier(new Node[]{submitButton}, event -> {
            String name = Styles.getTextFieldString(nameField);
            LocalDate date = datePicker.getValue();

            if (date.isAfter(LocalDate.now()) || name.isBlank()) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přidávání závodu",
                        "Nevalidní údaje.");
                event.consume();
            }
        });

        setResultConverter(buttonType -> {
            try {
                String name = Styles.getTextFieldString(nameField);
                LocalDate date = datePicker.getValue();

                if (buttonType == submitButtonType) {
                    return new Race(name, date);
                }
                return null;
            } finally {
                ControlUtils.reset(nameField);
                ControlUtils.reset(datePicker);
            }
        });
    }

    private static void updateButtonState(Node submitButton,
                                          TextField textField,
                                          DatePicker picker) {
        submitButton.setDisable(picker.getValue() == null
                || LocalDate.now().isBefore(picker.getValue())
                || textField.getText().isBlank());
    }
}
