package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.model.User;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.util.List;
import java.util.Optional;

public class UserFormDialog extends EntityFormDialog<Optional<User>> {
    private static final ButtonType CONFIRM_BUTTON_TYPE = new ButtonType("Potvrdit");
    private static final ButtonType DELETE_BUTTON_TYPE = new ButtonType("ODSTRANIT");

    /**
     * Constructs a user form dialog for editing or deleting the given user.
     *
     * @param user the user to edit or delete
     */
    public UserFormDialog(User user) {
        super("Uživatel", "Správa účtů",
                new ButtonType[]{CANCEL_BUTTON_TYPE, CONFIRM_BUTTON_TYPE, DELETE_BUTTON_TYPE});

        TextField field = new TextField(user.name());
        addFields(new Pair<>("Jméno", field));

        Button deleteButton = lookupButton(DELETE_BUTTON_TYPE);
        deleteButton.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.REMOVE_BUTTON_COLOR));

        setButtonEnabling(
                List.of(lookupButton(CONFIRM_BUTTON_TYPE)),
                List.of(field.textProperty()),
                () -> {
                    String text = Styles.getTextFieldString(field);
                    return !text.isBlank() && !text.equals(user.name());
                }
        );

        setResultConverter(type -> {
            if (type == CANCEL_BUTTON_TYPE) {
                // Fixme: this is so retarded
                return null; // result of this lambda gets wrapped in one layer of Optional
            }
            if (type == DELETE_BUTTON_TYPE) {
                return Optional.empty();
            }
            return Optional.of(new User(Styles.getTextFieldString(field), user.passwordHash()));
        });
    }
}
