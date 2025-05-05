package cz.muni.fi.pb175.regsys.GUI.forms;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Arrays;

public class LoginFormDialog extends EntityFormDialog<User> {
    private static final ButtonType loginButtonType = new ButtonType("Přihlásit", ButtonBar.ButtonData.YES);
    private static final ButtonType registerButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.YES);

    public LoginFormDialog(UserBase userBase) {
        super("Přihlášení / Registrace", "Zadejte uživatelské jméno a heslo",
                new ButtonType[]{loginButtonType, registerButtonType, cancelButtonType});

        addFields("Jméno");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Heslo");
        addFields(passwordField);

        Node loginButton = getDialogPane().lookupButton(loginButtonType);
        loginButton.setDisable(true);
        Node registerButton = getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        TextField usernameField = (TextField) fields.get("Jméno").getValue();

        TextField[] textFields = new TextField[]{usernameField, passwordField};
        for (TextField inputField : textFields) {
            inputField.textProperty().addListener((obs, old, nevv) ->
                    updateRegisterButtonState(new Node[]{registerButton, loginButton}, textFields));
        }

        loginButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            if (username.isBlank()) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování",
                        "Nebylo zadáno žádné uživatelské jméno.");
                event.consume();
            }

            if (!userBase.hasUser(username)) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Uživatel neexistuje.");
                event.consume(); // Prevents from closing
                return;
            }

            User user = userBase.getUserFromName(username);
            if (!user.verifyPassword(password)) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Špatné heslo.");
                event.consume();
            }
        });

        registerButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            if (username.isBlank() || password.isBlank()) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci",
                        "Nebylo zadáno žádné uživatelské jméno nebo heslo.");
                event.consume();
                return;
            }

            if (userBase.hasUser(username)) {
                Main.showAlert(Alert.AlertType.WARNING, "Chyba při registraci", "Uživatel již existuje.");
                event.consume();
                return;
            }

            userBase.addEntity(new User(username, password));
        });

        Platform.runLater(usernameField::requestFocus);

        setResultConverter(dialogButton -> {
            // Credentials are valid here, see above
            try {
                String username = Styles.getTextFieldString(usernameField);
                if (dialogButton != cancelButtonType) {
                    return userBase.getUserFromName(username);
                }
                return null;
            } finally {
                usernameField.setText("");
                passwordField.setText("");
            }
        });
    }

    private static void updateRegisterButtonState(Node[] buttons,
                                                  TextField[] textFields) {
        boolean disable = Arrays.stream(textFields).anyMatch(ctrl -> ctrl.getText().isBlank());
        for (var button : buttons) {
            button.setDisable(disable);
        }
    }
}
