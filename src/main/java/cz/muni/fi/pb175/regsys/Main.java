package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.data.TestDataGenerator;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.model.UserBase;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class Main extends Application {
    private final Button logOutButton = new Button("Log out");
    private final Button logInButton = new Button("Log in or register"); // todo: or 'Change User'

    private final Label currentUserLabel = new Label();

    private final TestDataGenerator testDataGenerator = new TestDataGenerator(); // todo: remove when DB connects
    private UserBase userBase;

    public static void main(String[] args) {
        launch();
    }

    private void setCurrentUser(User newCurrentUser) {
        userBase.setCurrentUser(newCurrentUser);
        if (userBase.getCurrentUser() != null) {
            currentUserLabel.setText(
                    "Currently logged in as: '" + userBase.getCurrentUser().getName() + "'");
            logOutButton.setDisable(false);
            logInButton.setText("Change User");
        } else {
            currentUserLabel.setText("No user logged in");
            logOutButton.setDisable(true);
            logInButton.setText("Log in or register");
        }
    }

    private void showLoginDialog(Stage owner) {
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
            String name = Styles.getTextFieldString(usernameTextField);
            System.out.printf("Login attempt as: %s; ", name);
            User user;
            if (!userBase.hasUser(name)) {
                System.out.println("No such user");
                return;
            }
            user = userBase.getUserFromName(name);
            if (!user.verifyPassword(Styles.getTextFieldString(passwordField))) {
                System.out.println("Invalid password");
                return;
            }

            setCurrentUser(user);
            System.out.println("Success");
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
            if (passwordField.getText().isBlank()) {
                System.out.println("Password may not be blank");
                return;
            }
            if (userBase.hasUser(name)) {
                System.out.println("User already exists");
                return;
            }
            user = new User(name, passwordField.getText());
            userBase.addUser(user);
            setCurrentUser(user);
            System.out.println("Success");
            dialog.close();
        });

        Scene dialogScene = new Scene(userLoginGrid, 300, 200);
        dialog.setScene(dialogScene);
        dialog.setOnCloseRequest(e -> {
            if (userBase.getCurrentUser() == null) {
                return;
            }
            dialog.close();
        });
        dialog.showAndWait();
    }

    @Override
    public void start(Stage stage) {
        userBase = UserBase.load();

        //setUserAgentStylesheet(STYLESHEET_MODENA);

        setCurrentUser(null);
        showMainStage(stage);
    }

    private void showMainStage(Stage stage) {
        logInButton.setOnAction(e -> showLoginDialog(stage));
        logOutButton.setOnAction(e -> {
            Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmationAlert.setTitle("Confirmation");
            confirmationAlert.setHeaderText("Are you sure?");
            confirmationAlert.setContentText("You will be logged out");

            Optional<ButtonType> res = confirmationAlert.showAndWait();
            if (res.isPresent() && res.get() == ButtonType.OK)
                setCurrentUser(null);
        });

        BorderPane layout = new BorderPane();
        layout.setStyle(Styles.getBackgroundColorStyle(Styles.DEF_BACKGROUND_COLOR));

        GridPane header = setUpHeader();
        layout.setTop(header);

        TabPane tabPane = setUpTabs();
        layout.setCenter(tabPane);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> userBase.serialize());
    }

    private TableView<Dog> getDogTable() {
        TableView<Dog> table = new TableView<>();

        TableColumn<Dog, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Dog, String> ownerColumn = new TableColumn<>("Owner");
        ownerColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOwner().name()));

        List<Dog> dogs = testDataGenerator.getDogs(10);

        var cols = table.getColumns();
        cols.add(nameColumn);
        cols.add(ownerColumn);

        table.getItems().addAll(dogs);

        return table;
    }

    private TabPane setUpTabs() {

        Tab racesTab = new Tab("Závody");
        racesTab.setClosable(false);

        TableView<Dog> dogTable = getDogTable();

        Tab dogsTab = new Tab("Psi");
        dogsTab.setContent(dogTable);

        TabPane tabPane = new TabPane(racesTab, dogsTab);
        tabPane.setStyle(Styles.getBackgroundColorStyle(Color.LAVENDER));

        return tabPane;
    }

    private GridPane setUpHeader() {
        GridPane header = new GridPane();
        Styles.setGridPadding(header, Styles.PADDING, Styles.PADDING);
        header.setStyle(Styles.getBackgroundColorStyle(Styles.DEF_HEADER_COLOR));
        header.add(currentUserLabel, 0, 0);
        header.add(logInButton, 0, 1);
        header.add(logOutButton, 1, 1);

        // TODO: move buttons somewhere nicer
        return header;
    }
}
