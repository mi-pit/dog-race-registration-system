package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.data.TestDataGenerator;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.DogRepository;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class Main extends Application {
    private static final String LOGIN_BUTTON_TEXT = "Přihlášení/Registrace";

    private final Button logOutButton = Styles.getHeaderButton("Odhlášení");
    private final Button logInButton = Styles.getHeaderButton(LOGIN_BUTTON_TEXT);

    private final Label currentUserLabel = new Label();
    private UserBase userBase;
    private DogRepository dogRepository;

    private TestDataGenerator testDataGenerator; // todo: remove when DB connects

    private Dialog<User> loginDialog;

    public static void main(String[] args) {
        launch();
    }

    private void setCurrentUser(User newCurrentUser) {
        userBase.setCurrentUser(newCurrentUser);
        if (userBase.getCurrentUser() != null) {
            currentUserLabel.setText("'" + userBase.getCurrentUser().getName() + "'");
            logOutButton.setDisable(false);
            logInButton.setText("Změnit uživatele");
        } else {
            currentUserLabel.setText("");
            logOutButton.setDisable(true);
            logInButton.setText(LOGIN_BUTTON_TEXT);
        }
    }

    private void showLoginDialog() {
        Optional<User> user = loginDialog.showAndWait();
        user.ifPresent(this::setCurrentUser);
    }

    private Dialog<User> setupLoginDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Přihlášení / Registrace");
        dialog.setHeaderText("Zadejte uživatelské jméno a heslo");

        ButtonType loginButtonType = new ButtonType("Přihlásit", ButtonBar.ButtonData.APPLY);
        ButtonType registerButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.APPLY);
        ButtonType cancelButtonType = new ButtonType("Zrušit", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, registerButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        Styles.setGridPadding(grid, Styles.PADDING, Styles.PADDING);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Jméno");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Heslo");

        grid.add(new Label("Jméno:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Heslo:"), 0, 1);
        grid.add(passwordField, 1, 1);

        Node loginButton = dialog.getDialogPane().lookupButton(loginButtonType);
        loginButton.setDisable(true);
        Node registerButton = dialog.getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
            boolean isInvalid = newValue.trim().isEmpty();
            loginButton.setDisable(isInvalid);
            registerButton.setDisable(isInvalid);
        });

        loginButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            if (username.isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování",
                        "Nebylo zadáno žádné uživatelské jméno.");
                event.consume();
            }

            if (!userBase.hasUser(username)) {
                showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Uživatel neexistuje.");
                event.consume(); // Prevents dialog from closing
                return;
            }

            User user = userBase.getUserFromName(username);
            if (!user.verifyPassword(password)) {
                showAlert(Alert.AlertType.WARNING, "Chyba při přihlašování", "Špatné heslo.");
                event.consume();
            }
        });

        registerButton.addEventFilter(ActionEvent.ACTION, event -> {
            String username = Styles.getTextFieldString(usernameField);
            String password = passwordField.getText();

            if (username.isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Chyba při registraci",
                        "Nebylo zadáno žádné uživatelské jméno.");
                event.consume();
            }

            if (userBase.hasUser(username)) {
                showAlert(Alert.AlertType.WARNING, "Chyba při registraci", "Uživatel již existuje.");
                event.consume();
            }

            userBase.addUser(new User(username, password));
        });

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(usernameField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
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

        return dialog;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        System.out.printf("Showing alert type=%s, title=%s, message=%s\n", type.name(), title, message);
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.showAndWait();
    }

    @Override
    public void start(Stage stage) {
        try {
            setUserAgentStylesheet(STYLESHEET_MODENA);
            userBase = UserBase.load();
            dogRepository = DogRepository.load();

            testDataGenerator = new TestDataGenerator(userBase);

            loginDialog = setupLoginDialog();

            setCurrentUser(null);
            showMainStage(stage);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error in main window", e.getMessage());
            System.exit(1);
        }
    }

    private void showMainStage(Stage stage) {
        logInButton.setOnAction(e -> showLoginDialog());
        logOutButton.setOnAction(e -> {
            Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmationAlert.setTitle("Potvrzení");
            confirmationAlert.setHeaderText("Jste si jisti?");
            confirmationAlert.setContentText("Budete odhlášeni");

            Optional<ButtonType> res = confirmationAlert.showAndWait();
            if (res.isPresent() && res.get() == ButtonType.OK)
                setCurrentUser(null);
        });

        BorderPane layout = new BorderPane();
        layout.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.DEF_BACKGROUND_COLOR));

        Pane header = setUpHeader();
        layout.setTop(header);

        TabPane tabPane = setUpTabs();
        layout.setCenter(tabPane);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            userBase.serialize();
            dogRepository.serialize();
        });
    }

    private TableView<Dog> getDogTable() {
        TableView<Dog> table = new TableView<>();

        TableColumn<Dog, String> nameColumn = new TableColumn<>("Jméno");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));

        TableColumn<Dog, String> ownerColumn = new TableColumn<>("Vlastník");
        ownerColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().owner().getName()));

        List<Dog> dogs = testDataGenerator.getDogs(100);

        var cols = table.getColumns();
        cols.add(nameColumn);
        cols.add(ownerColumn);

        table.getItems().addAll(dogs);

        table.setRowFactory(tv -> {
            TableRow<Dog> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Dog selectedDog = row.getItem();

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Dog Information");
                    alert.setHeaderText(selectedDog.name());
                    alert.setContentText("Owner: " + selectedDog.owner().getName());
                    alert.showAndWait();
                }
            });
            return row;
        });

        return table;
    }

    /* TableView<Race> */ Node getRacesTable() { // todo
        Label label = new Label("Závod :)");
        label.setPadding(new Insets(Styles.PADDING));

        return label;
    }

    private TabPane setUpTabs() {
        Tab racesTab = new Tab("Závody");
        racesTab.setClosable(false);
        racesTab.setContent(getRacesTable());

        Tab dogsTab = new Tab("Psi");
        dogsTab.setClosable(false);
        dogsTab.setContent(getDogTable());

        TabPane tabPane = new TabPane(dogsTab, racesTab);
        tabPane.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Color.LAVENDER));

        return tabPane;
    }

    private Pane setUpHeader() {
        GridPane loginHeaderGrid = new GridPane();
        Styles.setGridPadding(loginHeaderGrid, Styles.PADDING, Styles.PADDING);
        loginHeaderGrid.add(currentUserLabel, 0, 0);
        loginHeaderGrid.add(logInButton, 0, 1);
        loginHeaderGrid.add(logOutButton, 1, 1);


        BorderPane header = new BorderPane();
        header.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.DEF_HEADER_COLOR));
        header.setBorder(Styles.OUTSIDE_BORDER);

        header.setRight(loginHeaderGrid);

        Button dogRegButton = Styles.getHeaderButton("Zaregistrovat psa");
        Button raceRegButton = Styles.getHeaderButton("Přihlásit se k závodu"); // ?

        GridPane buttons = new GridPane();
        buttons.add(dogRegButton, 0, 0);
        buttons.add(raceRegButton, 1, 0);
        Styles.setGridPadding(buttons, Styles.PADDING, Styles.PADDING);

        header.setCenter(buttons);

        return header;
    }
}
