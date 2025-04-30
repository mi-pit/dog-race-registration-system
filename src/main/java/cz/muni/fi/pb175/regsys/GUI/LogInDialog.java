package cz.muni.fi.pb175.regsys.GUI;

import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.model.UserBase;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LogInDialog {
    public static void showLoginDialog(Stage owner, UserBase userBase) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);
        dialog.setTitle("Log in or Register");

        Label usernameFieldLabel = new Label("Username");
        Label passwordFieldLabel = new Label("Password");

        TextField usernameTextField = new TextField();
        PasswordField passwordField = new PasswordField();

        Button logInButton = new Button("Log in");
        Button registerButton = new Button("Register");

        GridPane userLoginGrid = new GridPane();
        Styles.setGridPadding(userLoginGrid, Styles.PADDING, Styles.PADDING);
        userLoginGrid.setBorder(Styles.getBorder(Color.rgb(0x20, 0x20, 0x20), 5));
        userLoginGrid.add(usernameFieldLabel, 0, 0);
        userLoginGrid.add(usernameTextField, 1, 0);
        userLoginGrid.add(passwordFieldLabel, 0, 1);
        userLoginGrid.add(passwordField, 1, 1);

        userLoginGrid.add(registerButton, 0, 2);
        userLoginGrid.add(logInButton, 1, 2);

        logInButton.setOnAction(e -> {
            String name = usernameTextField.getText();
            System.out.printf("Login attempt as: %s; ", name);
            User user;
            if (!userBase.hasUser(name)) {
                System.out.println("No such user");
                return;
            }
            user = userBase.getUserFromName(name);
            if (!user.verifyPassword(passwordField.getText())) {
                System.out.println("Invalid password");
                return;
            }

            System.out.println("Success");
            userBase.setCurrentUser(user);
            dialog.close();
        });

        registerButton.setOnAction(e -> {
            String name = usernameTextField.getText();
            System.out.printf("Registration attempt as: '%s'; ", name);
            if (name.isBlank()) {
                System.out.println("Invalid name");
                return;
            }
            User user;
            if (userBase.hasUser(name)) {
                System.out.println("User already exists");
                return;
            }
            if (passwordField.getText().isBlank()) {
                System.out.println("Password may not be blank");
                return;
            }
            user = new User(name, passwordField.getText());
            userBase.addUser(user);
            System.out.println("Success");
            userBase.setCurrentUser(user);
            dialog.close();
        });

        Scene dialogScene = new Scene(userLoginGrid, 300, 200);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }
}
