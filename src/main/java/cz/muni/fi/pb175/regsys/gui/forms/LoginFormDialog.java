package cz.muni.fi.pb175.regsys.gui.forms;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.repository.UserRepository;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LoginFormDialog extends EntityFormDialog<User> {
    private static final ButtonType LOGIN_BUTTON_TYPE = new ButtonType("Přihlásit", ButtonBar.ButtonData.YES);
    private static final ButtonType REGISTER_BUTTON_TYPE = new ButtonType("Registrovat", ButtonBar.ButtonData.YES);

    /**
     * Constructs a login and registration dialog.
     * <p>
     * Allows users to input a username and password. If logging in, the credentials are validated
     * against the {@link UserRepository}. If registering, the system ensures that the username is not already taken.
     *
     * @param userBase the {@link UserRepository} for validating and storing user credentials
     */
    public LoginFormDialog(UserRepository userBase) {
        super("Přihlášení / Registrace", "Zadejte uživatelské jméno a heslo",
                new ButtonType[]{LOGIN_BUTTON_TYPE, REGISTER_BUTTON_TYPE, CANCEL_BUTTON_TYPE});

        addFields("Jméno");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Heslo");
        addFields(Map.of("Heslo", passwordField));

        Button loginButton = (Button) getDialogPane().lookupButton(LOGIN_BUTTON_TYPE);
        loginButton.setDisable(true);
        Button registerButton = (Button) getDialogPane().lookupButton(REGISTER_BUTTON_TYPE);

        TextField usernameField = (TextField) fields.get("Jméno").getValue();

        TextField[] textFields = new TextField[]{usernameField, passwordField};
        setButtonEnabling(List.of(registerButton, loginButton),
                Arrays.stream(textFields).map(TextInputControl::textProperty).collect(Collectors.toUnmodifiableList()),
                () -> Arrays.stream(textFields).noneMatch(f -> f.getText().isBlank()));

        loginButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            User maybeUser = userBase.findByName(username);
            if (maybeUser == null) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Uživatel neexistuje.");
                event.consume(); // Prevents from closing
                return;
            }

            if (!maybeUser.verifyPassword(password)) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Špatné heslo.");
                event.consume();
            }
        });

        registerButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            if (userBase.findByName(username) != null) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci", "Uživatel již existuje.");
                event.consume();
                return;
            }

            userBase.add(new User(username, password));
        });

        Platform.runLater(usernameField::requestFocus);

        setResultConverter(dialogButton -> {
            // Credentials are valid here, see above
            if (dialogButton == CANCEL_BUTTON_TYPE) {
                return null;
            }
            String username = Styles.getTextFieldString(usernameField);
            return userBase.findByName(username);
        });
    }
}
