package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.model.Race;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class RaceFormDialog extends EntityFormDialog<Race> {
    private static final ButtonType submitButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.FINISH);

    public RaceFormDialog() {
        super("Přidat nový závod", "Zadejte údaje",
                new ButtonType[]{submitButtonType, cancelButtonType});

        addFields("Název", "2", "3", "4");
        TextField nameField = (TextField) fields.get("Název").getValue();

        nameField.textProperty().addListener((obs, old, nevv) -> // todo
                getDialogPane().lookupButton(submitButtonType).setDisable(nevv.isBlank()));

        setResultConverter(buttonType -> {
            String name = Styles.getTextFieldString(nameField);

            for (var pair : fields.values()) {
                TextField textField = (TextField) pair.getValue();
                textField.setText("");
            }

            if (buttonType == submitButtonType) {
                return new Race(name, LocalDate.now());
            }
            return null;
        });
    }
}
