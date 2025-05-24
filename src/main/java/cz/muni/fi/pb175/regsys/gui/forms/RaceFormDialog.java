package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.util.ControlUtils;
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

    /**
     * Creates a new dialog for adding a race.
     * The dialog is initialized with empty input fields.
     */
    public RaceFormDialog() {
        this(null);
    }

    /**
     * Creates a dialog for editing an existing race or adding a new one.
     *
     * @param race the race to edit, or {@code null} to create a new race
     */
    public RaceFormDialog(Race race) {
        super(race == null ? "Přidat nový závod" : "Změnit údaje o závodu", "Zadejte údaje",
                new ButtonType[]{SUBMIT_BUTTON_TYPE, CANCEL_BUTTON_TYPE});

        addFields(NAME_FIELD_NAME);
        final TextField nameField = (TextField) fields.get(NAME_FIELD_NAME).getValue();

        final DatePicker datePicker = ControlUtils.getFormDatePicker(DATE_FIELD_NAME);
        addFields(new Pair<>(DATE_FIELD_NAME, datePicker));

        if (race != null) {
            nameField.setText(race.name());
            datePicker.setValue(race.date());
            // TODO: set winner
        }

        setButtonEnabling(List.of(lookupButton(SUBMIT_BUTTON_TYPE)),
                List.of(nameField.textProperty(), datePicker.valueProperty()),
                () -> {
                    String name = nameField.getText();
                    LocalDate date = datePicker.getValue();

                    return date != null && LocalDate.now().isAfter(date) && !name.isBlank();
                });

        setResultConverter(buttonType -> {
            if (buttonType == CANCEL_BUTTON_TYPE) {
                return null;
            }
            String name = Styles.getTextFieldString(nameField);
            return new Race(name, datePicker.getValue());
        });
    }
}
