package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import cz.muni.fi.pb175.regsys.util.ControlUtils;
import javafx.beans.property.Property;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DogRegistrationFormDialog extends EntityFormDialog<Dog> {
    private static final ButtonType REGISTER_BUTTON_TYPE =
            new ButtonType("Potvrdit", ButtonBar.ButtonData.YES);

    private static final String NAME_FIELD_NAME = "Jméno";
    private static final String RACE_FIELD_NAME = "Rasa";
    private static final String SIZE_FIELD_NAME = "Velikost";
    private static final String BIRTH_FIELD_NAME = "Datum narození";

    private DogRegistrationFormDialog(UserBase users, Dog dog) {
        super(dog != null ? "Změna údajů" : "Přihlášení / Registrace",
                "Zadejte údaje",
                new ButtonType[]{REGISTER_BUTTON_TYPE, CANCEL_BUTTON_TYPE});

        final DatePicker birthDatePicker = ControlUtils.getFormDatePicker(BIRTH_FIELD_NAME);
        final ComboBox<DogSize> sizeComboBox = ControlUtils.getComboBox(SIZE_FIELD_NAME, DogSize.values());

        addFields(NAME_FIELD_NAME, RACE_FIELD_NAME);
        addFields(
                new Pair<>(BIRTH_FIELD_NAME, birthDatePicker),
                new Pair<>(SIZE_FIELD_NAME, sizeComboBox));

        Button registerButton = lookupButton(REGISTER_BUTTON_TYPE);
        registerButton.setDisable(true);

        TextField nameField = (TextField) fields.get(NAME_FIELD_NAME).getValue();
        TextField raceField = (TextField) fields.get(RACE_FIELD_NAME).getValue();

        if (dog != null) {
            nameField.setText(dog.name());
            raceField.setText(dog.race());
            birthDatePicker.setValue(dog.birthDate());
            sizeComboBox.setValue(dog.size());
        }

        List<Property<?>> properties =
                Stream.of(nameField, raceField)
                        .map(textField -> (Property<?>) textField.textProperty())
                        .collect(Collectors.toList());
        properties.add(sizeComboBox.valueProperty());

        setButtonEnabling(List.of(registerButton), properties,
                () -> {
                    String name = Styles.getTextFieldString(nameField);
                    String race = Styles.getTextFieldString(raceField);
                    DogSize size = sizeComboBox.getValue();
                    LocalDate birthDate = birthDatePicker.getValue();

                    return !name.isBlank() && !race.isBlank()
                            && size != null && birthDate != null
                            && birthDate.isBefore(LocalDate.now());
                });

        setResultConverter(dialogButton -> {
            // Fields are valid here, see above
            try {
                if (dialogButton == CANCEL_BUTTON_TYPE)
                    return null;

                String name = Styles.getTextFieldString(nameField);
                String race = Styles.getTextFieldString(raceField);
                DogSize size = sizeComboBox.getValue();
                LocalDate birthDate = birthDatePicker.getValue();

                assert users != null || dog != null;
                return new Dog(name, users != null ? users.getCurrentUser() : dog.owner(),
                        birthDate, size, race);
            } finally {
                ControlUtils.reset(nameField);
                ControlUtils.reset(raceField);
                ControlUtils.reset(birthDatePicker);
                ControlUtils.reset(sizeComboBox);
            }
        });
    }

    public DogRegistrationFormDialog(Dog dog) {
        this(null, dog);
    }

    public DogRegistrationFormDialog(UserBase users) {
        this(users, null);
    }
}
