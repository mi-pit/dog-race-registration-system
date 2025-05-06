package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.Util.ControlUtils;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;

public class DogRegistrationFormDialog extends EntityFormDialog<Dog> {
    private static final ButtonType registerButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.YES);
    private static final ButtonType cancelButtonType = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);

    private static final String NAME_FIELD_NAME = "Jméno";
    private static final String RACE_FIELD_NAME = "Rasa";
    private static final String SIZE_FIELD_NAME = "Velikost";
    private static final String BIRTH_FIELD_NAME = "Datum narození";

    public DogRegistrationFormDialog(UserBase users) {
        super("Přihlášení / Registrace", "Zadejte údaje",
                new ButtonType[]{registerButtonType, cancelButtonType});

        DatePicker birthDatePicker = new DatePicker();
        birthDatePicker.setEditable(false);
        birthDatePicker.setPromptText(BIRTH_FIELD_NAME);

        ComboBox<DogSize> sizeComboBox = new ComboBox<>();
        sizeComboBox.getItems().addAll(DogSize.values());
        sizeComboBox.setPromptText(SIZE_FIELD_NAME);

        addFields(NAME_FIELD_NAME, RACE_FIELD_NAME);
        addFields(List.of(
                new Pair<>(BIRTH_FIELD_NAME, birthDatePicker),
                new Pair<>(SIZE_FIELD_NAME, sizeComboBox)));

        Node registerButton = getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        TextField nameField = (TextField) fields.get(NAME_FIELD_NAME).getValue();
        TextField raceField = (TextField) fields.get(RACE_FIELD_NAME).getValue();

        TextField[] textFields = new TextField[]{nameField, raceField};
        for (TextField inputField : textFields) {
            inputField.textProperty().addListener((obs, old, nevv) ->
                    updateRegisterButtonState(registerButton, textFields, sizeComboBox));
        }
        sizeComboBox.valueProperty().addListener((obs, oldVal, newVal) ->
                updateRegisterButtonState(registerButton, textFields, sizeComboBox));

        setResultVerifier(new Node[]{registerButton}, event -> {
            String name = Styles.getTextFieldString(nameField); // todo: check date
            String race = Styles.getTextFieldString(raceField);
            DogSize size = sizeComboBox.getValue();
            LocalDate birthDate = birthDatePicker.getValue();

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
            if (birthDate == null) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci psa",
                        "Nebylo zadáno žádné datum narození.");
                event.consume();
            }
        });

        setResultConverter(dialogButton -> {
            // Fields are valid here, see above
            try {
                if (dialogButton == cancelButtonType)
                    return null;

                String name = Styles.getTextFieldString(nameField);
                String race = Styles.getTextFieldString(raceField);
                DogSize size = sizeComboBox.getValue();
                LocalDate birthDate = birthDatePicker.getValue();

                return new Dog(name, users.getCurrentUser(), birthDate, size, race);
            } finally {
                for (TextField field : textFields)
                    ControlUtils.reset(field);
                ControlUtils.reset(birthDatePicker);
                ControlUtils.reset(sizeComboBox);
            }
        });
    }

    private static void updateRegisterButtonState(Node registerButton,
                                                  TextField[] textFields,
                                                  ComboBoxBase<?> comboBox) {
        boolean fieldsFilled = comboBox.getValue() != null;
        for (TextField ctrl : textFields) {
            fieldsFilled = fieldsFilled && !ctrl.getText().isBlank();
        }
        registerButton.setDisable(!fieldsFilled);
    }
}
