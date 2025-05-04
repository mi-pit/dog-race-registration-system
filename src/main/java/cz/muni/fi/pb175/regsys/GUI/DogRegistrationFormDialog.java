package cz.muni.fi.pb175.regsys.GUI;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;

public class DogRegistrationFormDialog extends EntityFormDialog<Dog> {
    private static final ButtonType registerButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.YES);
    private static final ButtonType cancelButtonType = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);

    private final String nameFieldName = "Jméno";
    private final String raceFieldName = "Rasa";
    private final String sizeFieldName = "Velikost";

    public DogRegistrationFormDialog(UserBase users) {
        super("Přihlášení / Registrace", "Zadejte údaje",
                new ButtonType[]{registerButtonType, cancelButtonType});

        DatePicker birthDatePicker = new DatePicker();
        birthDatePicker.setEditable(false);

        addFields("Jméno", "Rasa", "Velikost");
        addFields(List.of(new Pair<>("Datum narození", birthDatePicker)));

        Node registerButton = getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        TextField nameField = (TextField) fields.get(nameFieldName).getValue();
        TextField raceField = (TextField) fields.get(raceFieldName).getValue();
        TextField sizeField = (TextField) fields.get(sizeFieldName).getValue();

        TextField[] textFields = new TextField[]{nameField, raceField, sizeField};
        for (TextField inputField : textFields) {
            inputField.textProperty().addListener((observable, oldValue, newValue) -> {
                boolean isInvalid = newValue.isBlank();
                registerButton.setDisable(isInvalid);
            });
        }

        registerButton.addEventFilter(ActionEvent.ACTION, event -> {
            String name = Styles.getTextFieldString(nameField);
            String race = Styles.getTextFieldString(raceField);
            String size = Styles.getTextFieldString(sizeField);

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
            if (size.isBlank()) {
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

                return new Dog(name, users.getCurrentUser(), birthDate);
            } finally {
                for (TextField field : textFields) {
                    field.setText("");
                }
                birthDatePicker.setValue(null); // hope this doesn't throw NullPointerException
            }
        });
    }
}
