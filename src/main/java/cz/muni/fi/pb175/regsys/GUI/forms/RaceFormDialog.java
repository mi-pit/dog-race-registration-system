package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.util.ControlUtils;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;

public class RaceFormDialog extends EntityFormDialog<Race> {
    private static final String DATE_FIELD_NAME = "Datum konání";
    private static final String NAME_FIELD_NAME = "Název";

    private static final ButtonType SUBMIT_BUTTON_TYPE = new ButtonType("Potvrdit", ButtonBar.ButtonData.YES);

    public RaceFormDialog() {
        this(null);
    }

    public RaceFormDialog(Race race) {
        super(race == null ? "Přidat nový závod" : "Změnit údaje o závodu", "Zadejte údaje",
                new ButtonType[]{SUBMIT_BUTTON_TYPE, CANCEL_BUTTON_TYPE});

        addFields(NAME_FIELD_NAME);
        final TextField nameField = (TextField) fields.get(NAME_FIELD_NAME).getValue();

        DatePicker datePicker = ControlUtils.getFormDatePicker(DATE_FIELD_NAME);
        addFields(new Pair<>(DATE_FIELD_NAME, datePicker));

        if (race != null) {
            nameField.setText(race.getName());
            datePicker.setValue(race.getDate());
            // TODO: set winner
        }

        Button submitButton = lookupButton(SUBMIT_BUTTON_TYPE);
        submitButton.setDisable(true);
        setButtonEnabling(List.of(submitButton),
                List.of(nameField.textProperty(), datePicker.valueProperty()),
                () -> {
                    String name = nameField.getText();
                    LocalDate date = datePicker.getValue();

                    return date != null && LocalDate.now().isAfter(date) && !name.isBlank();
                });

        setResultConverter(buttonType -> {
            try {
                if (buttonType == CANCEL_BUTTON_TYPE)
                    return null;

                String name = Styles.getTextFieldString(nameField);
                return new Race(name, datePicker.getValue());
            } finally {
                ControlUtils.reset(nameField);
                ControlUtils.reset(datePicker);
            }
        });
    }
}
