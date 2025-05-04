package cz.muni.fi.pb175.regsys.GUI;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;

public class DogRegistrationFormDialog extends EntityFormDialog<Dog> {
    private static final ButtonType registerButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.YES);
    private static final ButtonType cancelButtonType = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);

    private static final String nameFieldName = "Jméno";
    private static final String raceFieldName = "Rasa";
    private static final String sizeFieldName = "Velikost";
    private static final String birthFieldName = "Datum narození";

    public DogRegistrationFormDialog(UserBase users) {
        super("Přihlášení / Registrace", "Zadejte údaje",
                new ButtonType[]{registerButtonType, cancelButtonType});

        DatePicker birthDatePicker = new DatePicker();
        birthDatePicker.setEditable(false);

        ComboBox<DogSize> sizeComboBox = new ComboBox<>();
        sizeComboBox.getItems().addAll(DogSize.values());

        addFields(nameFieldName, raceFieldName);
        addFields(List.of(
                new Pair<>(birthFieldName, birthDatePicker),
                new Pair<>(sizeFieldName, sizeComboBox)));

        Node registerButton = getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        TextField nameField = (TextField) fields.get(nameFieldName).getValue();
        TextField raceField = (TextField) fields.get(raceFieldName).getValue();

        TextField[] textFields = new TextField[]{nameField, raceField};
        for (TextField inputField : textFields) {
            inputField.textProperty().addListener((obs, old, nevv) ->
                    updateRegisterButtonState(registerButton, textFields, sizeComboBox, birthDatePicker));
        }
        sizeComboBox.valueProperty().addListener((obs, oldVal, newVal) ->
                updateRegisterButtonState(registerButton, textFields, sizeComboBox, birthDatePicker));

        registerButton.addEventFilter(ActionEvent.ACTION, event -> {
            String name = Styles.getTextFieldString(nameField);
            String race = Styles.getTextFieldString(raceField);
            DogSize size = sizeComboBox.getValue();

            if (name.isBlank()) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci psa",
                        "Nebylo zadáno žádné jméno.");
                event.consume();
            }
            if (race.isBlank()) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci psa",
                        "Nebyla zadána žádná rasa.");
                event.consume();
            }
            if (size == null) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci psa",
                        "Nebyla zadána žádná velikost.");
                event.consume();
            }
        });


        setResultConverter(dialogButton -> {
            // Fields are valid here, see above
            try {
                if (dialogButton == cancelButtonType)
                    return null;

                String name = Styles.getTextFieldString(nameField);
                LocalDate birthDate = birthDatePicker.getValue();
                DogSize size = sizeComboBox.getValue();

                return new Dog(name, users.getCurrentUser(), birthDate, size);
            } finally {
                for (TextField field : textFields) {
                    field.setText("");
                }
                birthDatePicker.setValue(null); // sure hope this doesn't throw NullPointerException
            }
        });
    }

    private void updateRegisterButtonState(Node registerButton,
                                           TextField[] textFields,
                                           ComboBox<?> comboBox,
                                           DatePicker datePicker) {
        boolean fieldsFilled = comboBox.getValue() != null && datePicker.getValue() != null;
        for (TextField ctrl : textFields) {
            fieldsFilled = fieldsFilled && !ctrl.getText().isBlank();
        }
        registerButton.setDisable(!fieldsFilled);
    }
}
