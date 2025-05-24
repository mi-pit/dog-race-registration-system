package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.repository.DogRepository;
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

public class DogFormDialog extends EntityFormDialog<Dog> {
    private static final ButtonType REGISTER_BUTTON_TYPE =
            new ButtonType("Potvrdit", ButtonBar.ButtonData.YES);

    private static final ButtonType REMOVE_BUTTON_TYPE =
            new ButtonType("ODSTRANIT", ButtonBar.ButtonData.NO);

    private static final String NAME_FIELD_NAME = "Jméno";
    private static final String RACE_FIELD_NAME = "Rasa";
    private static final String SIZE_FIELD_NAME = "Velikost";
    private static final String BIRTH_FIELD_NAME = "Datum narození";

    private DogFormDialog(User user, Dog dog, DogRepository dogs) {
        super(dog != null ? "Změna údajů" : "Přihlášení / Registrace",
                "Zadejte údaje",
                new ButtonType[]{REGISTER_BUTTON_TYPE, CANCEL_BUTTON_TYPE});

        final DatePicker birthDatePicker = ControlUtils.getFormDatePicker(BIRTH_FIELD_NAME);
        final ComboBox<DogSize> sizeComboBox = ControlUtils.getComboBox(SIZE_FIELD_NAME, DogSize.values());

        addFields(NAME_FIELD_NAME, RACE_FIELD_NAME);
        addFields(
                new Pair<>(BIRTH_FIELD_NAME, birthDatePicker),
                new Pair<>(SIZE_FIELD_NAME, sizeComboBox)
        );

        TextField nameField = (TextField) fields.get(NAME_FIELD_NAME).getValue();
        TextField raceField = (TextField) fields.get(RACE_FIELD_NAME).getValue();

        if (dog != null) {
            nameField.setText(dog.name());
            raceField.setText(dog.race());
            birthDatePicker.setValue(dog.birthDate());
            sizeComboBox.setValue(dog.size());

            getDialogPane().getButtonTypes().add(REMOVE_BUTTON_TYPE);
            Button removeButton = lookupButton(REMOVE_BUTTON_TYPE);
            removeButton.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.REMOVE_BUTTON_COLOR));

            removeButton.setOnAction(e -> {
                if (Main.getUserConfirmation()) {
                    System.out.println("Removing dog");
                    dogs.deleteByName(dog.name());
                }
            });
        }

        List<Property<?>> properties =
                Stream.of(nameField, raceField)
                        .map(textField -> (Property<?>) textField.textProperty())
                        .collect(Collectors.toList());
        properties.add(sizeComboBox.valueProperty());
        properties.add(birthDatePicker.valueProperty());

        setButtonEnabling(List.of(lookupButton(REGISTER_BUTTON_TYPE)), properties,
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
            if (dialogButton == CANCEL_BUTTON_TYPE || dialogButton == REMOVE_BUTTON_TYPE) {
                return null;
            }

            String name = Styles.getTextFieldString(nameField);
            String race = Styles.getTextFieldString(raceField);
            DogSize size = sizeComboBox.getValue();
            LocalDate birthDate = birthDatePicker.getValue();

            assert (user != null || dog != null) && dogs != null;
            return new Dog(name, user != null ? user : dog.owner(),
                    birthDate, size, race);
        });
    }

    /**
     * Constructs a dialog for editing an existing dog.
     *
     * @param dog the {@link Dog} to edit
     * @param dogs the {@link DogRepository} used to update or remove the dog
     */
    public DogFormDialog(Dog dog, DogRepository dogs) {
        this(null, dog, dogs);
    }

    /**
     * Constructs a dialog for registering a new dog for the given owner.
     *
     * @param owner the {@link User} who is registering the dog
     * @param dogs the {@link DogRepository} used to store the new dog
     */
    public DogFormDialog(User owner, DogRepository dogs) {
        this(owner, null, dogs);
    }
}
