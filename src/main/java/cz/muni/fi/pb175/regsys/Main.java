package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.gui.EntityTable;
import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.gui.entity.EntityWindow;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.DogDecorator;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.RaceDecorator;
import cz.muni.fi.pb175.regsys.gui.forms.DogFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.LoginFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.RaceFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.UserFormDialog;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;
import cz.muni.fi.pb175.regsys.storage.repository.DogRepository;
import cz.muni.fi.pb175.regsys.storage.repository.RaceRepository;
import cz.muni.fi.pb175.regsys.storage.repository.UserRepository;
import cz.muni.fi.pb175.regsys.util.StringUtils;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Pair;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cz.muni.fi.pb175.regsys.gui.Styles.PADDING;
import static cz.muni.fi.pb175.regsys.gui.Styles.getHeaderButton;
import static cz.muni.fi.pb175.regsys.util.StringUtils.toStringNullable;

/**
 * Main application class for the dog race registration system.
 * Handles the UI setup, user authentication, and entity management (Dogs, Races, Users).
 * <p>
 * The application distinguishes between regular users and an admin user with extra permissions.
 * Uses SQLite for data persistence through corresponding repositories.
 */
public class Main extends Application {
    /* TODO?
        context menus, tooltips */

    // for testing purposes; realistically it would be done somewhat differently
    private static final User ADMIN_USER = new User("Admin", "ADMIN123");

    private static final String LOGIN_PROMPT_TEXT = "Přihlášení/Registrace";

    private final Button logOutButton = getHeaderButton("Odhlášení");
    private final Button logInButton = getHeaderButton(LOGIN_PROMPT_TEXT);
    private final Button dogRegButton = getHeaderButton("Zaregistrovat psa");
    /* these two are only visible to ADMIN_USER */
    private final Button raceRegButton = getHeaderButton("Přidat závod");
    private final Button manageUsersButton = getHeaderButton("Spravovat uživatelské účty");

    /* shows who (if anyone) is currently logged in */
    private final Label currentUserLabel = new Label();

    /* "cache" for tables */
    private final ObservableList<Dog> observableDogsList = FXCollections.observableArrayList();
    private final ObservableList<Race> observableRacesList = FXCollections.observableArrayList();

    /* Repositories "connected" to the database */
    private UserRepository userRepository;
    private DogRepository dogRepository;
    private RaceRepository raceRepository;

    private User currentUser = null;

    /**
     * Entry point for launching the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * Displays a generic error alert with a stack trace from the provided exception.
     *
     * @param e the exception to be shown
     */
    public static void showExceptionAlert(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Chyba");
        alert.setHeaderText("Výjimka v hlavním okně aplikace");

        TextArea textArea = new TextArea(StringUtils.getExceptionStackTrace(e));
        textArea.setEditable(false);
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefWidth(textArea.getPrefWidth());
        alert.showAndWait();
    }

    /**
     * Shows a standard alert dialog.
     *
     * @param type    the type of alert (e.g., ERROR, INFORMATION)
     * @param title   the title of the alert window
     * @param message the message to display in the alert
     */
    public static void showAlert(Alert.AlertType type, String title, String message) {
        System.out.printf("Showing alert type=%s, title='%s', message='%s'\n", type.name(), title, message);
        Alert alert = new Alert(type);
        alert.getDialogPane().getStylesheets().add(Styles.STYLESHEET);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.showAndWait();
    }

    /**
     * Prompts the user with a default confirmation dialog.
     *
     * @return true if user confirms, false otherwise
     */
    public static boolean getUserConfirmation() {
        return getUserConfirmation("Jste si jisti?", "Tuto operaci nelze vrátit");
    }

    /**
     * Prompts the user with a customizable confirmation dialog.
     *
     * @param title      the title of the confirmation dialog
     * @param headerText the message in the dialog
     * @return true if user confirms, false otherwise
     */
    public static boolean getUserConfirmation(String title, String headerText) {
        System.out.println("Getting user confirmation");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.getDialogPane().getStylesheets().add(Styles.STYLESHEET);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        Optional<ButtonType> optType = alert.showAndWait();
        return optType.isPresent() && optType.get() == ButtonType.OK;
    }

    private static ComboBox<Dog> getDogComboBox(ObservableList<Dog> filtered) {
        ComboBox<Dog> dogComboBox = new ComboBox<>(filtered);
        dogComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Dog dog) {
                return dog == null ? "/" : StringUtils.getDogNameWithOwner(dog);
            }

            @Override
            public Dog fromString(String s) {
                return null;
            }
        });
        return dogComboBox;
    }

    private void setCurrentUser(User newCurrentUser) {
        currentUser = newCurrentUser;
        if (currentUser != null) {
            currentUserLabel.setText(currentUser.name());
            logOutButton.setDisable(false);
            logInButton.setText("Změnit uživatele");
        } else {
            currentUserLabel.setText("");
            logOutButton.setDisable(true);
            logInButton.setText(LOGIN_PROMPT_TEXT);
        }
        raceRegButton.setVisible(ADMIN_USER.equals(newCurrentUser));
        manageUsersButton.setVisible(ADMIN_USER.equals(newCurrentUser));
    }

    private void showLoginDialog() {
        new LoginFormDialog(userRepository).showAndWait().ifPresent(this::setCurrentUser);
    }

    private void showDogFormDialog(Dog dog) {
        if (currentUser == null) {
            showAlert(Alert.AlertType.INFORMATION, "Registrace",
                    "Pro registraci psa se musíte přihlásit");
            return;
        }
        final Dialog<Dog> dialog = dog == null
                ? new DogFormDialog(currentUser, dogRepository)
                : new DogFormDialog(dog, dogRepository);
        dialog.showAndWait().ifPresent(d -> {
            if (dog != null) {
                dogRepository.deleteByName(dog.name());
            }
            dogRepository.add(d);
        });
        updateDogsTable();
    }

    private void showRaceFormDialog() {
        RaceFormDialog form = new RaceFormDialog();

        form.showAndWait().ifPresent(e -> {
            raceRepository.add(e);
            updateRacesTable();
        });
    }

    private void showUserManagementDialog() {
        Dialog<Void> showUsersDialog = new Dialog<>();
        showUsersDialog.setTitle("Uživatelé");
        showUsersDialog.setHeaderText("Správa uživatelských účtů");

        DialogPane pane = showUsersDialog.getDialogPane();
        pane.getStylesheets().add(Styles.STYLESHEET);
        pane.getButtonTypes().add(ButtonType.CLOSE);
        pane.setPrefWidth(400);

        List<User> usersWithoutAdmin = userRepository.findAll().stream().filter(u -> !ADMIN_USER.equals(u)).toList();
        ListView<User> listView = new ListView<>(FXCollections.observableArrayList(usersWithoutAdmin));
        pane.setContent(listView);

        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() != 2) {
                return;
            }

            User selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }

            UserFormDialog editUserDialog = new UserFormDialog(selected);
            Optional<Optional<User>> optoptUser = editUserDialog.showAndWait();
            if (optoptUser.isEmpty()) {
                // cancel button was pressed
                return;
            }

            Optional<User> optUser = optoptUser.get();
            if (optUser.isEmpty()) { // delete button was pressed
                if (dogRepository.findAll().stream().anyMatch(d -> d.owner().equals(selected))) {
                    showAlert(Alert.AlertType.ERROR, "Nelze smazat", "Uživatel vlastní psy.");
                    return;
                }
                userRepository.deleteById(selected.id());
            } else {
                userRepository.updateUser(selected, optUser.get());
            }

            listView.getItems().setAll(userRepository.findAll().stream().filter(u -> !ADMIN_USER.equals(u)).toList());
            updateDogsTable();
        });

        showUsersDialog.showAndWait();
    }

    @Override
    public void start(Stage stage) {
        try {
            SQLiteDatabaseManager.createProductionInstance().initSchema();

            userRepository = new UserRepository();
            addAdminUser();

            dogRepository = new DogRepository();
            raceRepository = new RaceRepository();

            observableDogsList.setAll(dogRepository.findAll());

            setCurrentUser(null);
            showMainStage(stage);
        } catch (Exception e) {
            e.printStackTrace();
            showExceptionAlert(e);
        }
    }

    /**
     * Sets the admin user to ensure account integrity
     */
    private void addAdminUser() {
        User found = userRepository.findByName(ADMIN_USER.name());
        if (found != null) {
            userRepository.deleteById(found.id());
        }
        userRepository.add(ADMIN_USER);
    }

    private void showMainStage(Stage stage) {
        logInButton.setOnAction(e -> showLoginDialog());
        logOutButton.setOnAction(e -> {
            if (getUserConfirmation("Jste si jisti?", "Budete odhlášeni")) {
                setCurrentUser(null);
            }
        });
        dogRegButton.setOnAction(e -> showDogFormDialog(null));
        raceRegButton.setOnAction(e -> showRaceFormDialog());
        manageUsersButton.setOnAction(e -> showUserManagementDialog());

        BorderPane layout = new BorderPane();

        Pane header = setUpHeader();
        layout.setTop(header);

        TabPane tabPane = setUpTabs();
        // TODO: move "Add Dog/Race" buttons here somewhere (center)
        layout.setCenter(tabPane);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);

        scene.getStylesheets().add(Styles.STYLESHEET);

        stage.show();
    }

    private void updateDogsTable() {
        observableDogsList.setAll(dogRepository.findAll());
    }

    private void updateRacesTable() {
        observableRacesList.setAll(raceRepository.findAll());
    }

    private TableView<Dog> setupDogTable() {
        EntityTable<Dog> table = new EntityTable<>(observableDogsList,
                List.of(new Pair<>("Jméno", Dog::name),
                        new Pair<>("Vlastník", dog -> dog.owner().name()),
                        new Pair<>("Velikost", dog -> dog.size().displayName()),
                        new Pair<>("Rasa", Dog::race),
                        new Pair<>("Věk", dog -> String.valueOf(
                                Period.between(dog.birthDate(), LocalDate.now()).getYears()))
                ),
                dog -> {
                    assert dog == null || dog.owner() != null;
                    return ADMIN_USER.equals(currentUser) || (dog != null && dog.owner().equals(currentUser));
                }
        );
        updateDogsTable();

        table.setShowItemFunction(clicked -> {
            if (clicked /* somehow */ == null) {
                return;
            }

            if (!clicked.owner().equals(currentUser) && !ADMIN_USER.equals(currentUser)) {
                new EntityWindow("Pes", new DogDecorator(clicked), EntityWindow.Entity.DOG).showAndWait();
                return;
            }

            showDogFormDialog(clicked);
        });

        table.setItemDeleter(clicked -> {
            if ((!clicked.owner().equals(currentUser) && !ADMIN_USER.equals(currentUser))
                    || !getUserConfirmation()) {
                return;
            }

            dogRepository.deleteByName(clicked.name());
            updateDogsTable();
        });

        return table;
    }

    private TableView<Race> setupRacesTable() {
        EntityTable<Race> table = new EntityTable<>(observableRacesList,
                List.of(new Pair<>("Název", Race::name),
                        new Pair<>("Datum", race -> toStringNullable(race.date())),
                        new Pair<>("Výherce", StringUtils::getRaceWinnerString)
                ),
                r -> ADMIN_USER.equals(currentUser)
        );
        table.setItems(observableRacesList);
        updateRacesTable();

        table.setShowItemFunction(clicked -> {
            if (!ADMIN_USER.equals(currentUser)) {
                Optional<ButtonType> clickedButton =
                        new EntityWindow("Závod", new RaceDecorator(clicked), EntityWindow.Entity.RACE)
                                .showAndWait();

                if (clickedButton.isEmpty()) {
                    return;
                }

                if (clickedButton.get() == EntityWindow.ADD_DOG_TO_RACE) {
                    if (currentUser == null || currentUser.equals(ADMIN_USER)) {
                        showAlert(Alert.AlertType.WARNING, "Přihlašte se",
                                "Pro registraci psa se musíte přihlásit");
                        return;
                    }

                    Dialog<Dog> addDogDialog = new Dialog<>();
                    addDogDialog.setTitle("Přihlášení pca");
                    ObservableList<Dog> filtered =
                            observableDogsList.filtered(dog -> Objects.equals(dog.owner(), currentUser));
                    if (filtered.isEmpty()) {
                        showAlert(Alert.AlertType.WARNING, "Nemáte žádného psa",
                                "Pro přihlášení psa k závodu musíte nějakého psa mít");
                        return;
                    }

                    ComboBox<Dog> dogComboBox = getDogComboBox(filtered);

                    DialogPane dialogPane = addDogDialog.getDialogPane();
                    dialogPane.getStylesheets().add(
                            Objects.requireNonNull(EntityTable.class.getResource("/dark-style.css")).toExternalForm());

                    GridPane grid = new GridPane();
                    Styles.setGridPadding(grid, PADDING, PADDING);
                    grid.add(new Label("Pes:"), 0, 0);
                    grid.add(dogComboBox, 1, 0);

                    dialogPane.setContent(grid);

                    dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

                    addDogDialog.setResultConverter(buttonType ->
                            buttonType == ButtonType.CANCEL
                                    ? null
                                    : dogComboBox.getValue()
                    );

                    Optional<Dog> maybeDog = addDogDialog.showAndWait();
                    System.out.println(maybeDog);
                    maybeDog.ifPresent(dog -> clicked.dogs().add(dog));
                }

                return;
            }

            Dialog<Race> dialog = new RaceFormDialog(clicked);
            Optional<Race> maybeRace = dialog.showAndWait();
            if (maybeRace.isEmpty()) {
                return;
            }

            raceRepository.deleteIfPresent(clicked);
            raceRepository.add(maybeRace.get());
            updateRacesTable();
        });

        table.setItemDeleter(item -> {
            if (!ADMIN_USER.equals(currentUser) || !getUserConfirmation()) {
                return;
            }

            raceRepository.deleteIfPresent(item);
            updateRacesTable();
        });

        return table;
    }

    private TabPane setUpTabs() {
        final Tab dogsTab = new Tab("Psi");
        dogsTab.setClosable(false);
        dogsTab.setContent(setupDogTable());

        final Tab racesTab = new Tab("Závody");
        racesTab.setClosable(false);
        racesTab.setContent(setupRacesTable());

        TabPane tabPane = new TabPane(dogsTab, racesTab);
        tabPane.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Color.LAVENDER));

        return tabPane;
    }

    private Pane setUpHeader() {
        GridPane loginHeaderGrid = new GridPane();
        Styles.setGridPadding(loginHeaderGrid, PADDING, PADDING);
        loginHeaderGrid.add(currentUserLabel, 0, 0);
        loginHeaderGrid.add(logInButton, 0, 1);
        loginHeaderGrid.add(logOutButton, 1, 1);


        BorderPane header = new BorderPane();
        header.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.DEF_HEADER_COLOR));
        header.setBorder(Styles.OUTSIDE_BORDER);

        header.setRight(loginHeaderGrid);

        GridPane buttons = new GridPane();
        buttons.add(dogRegButton, 0, 0);

        raceRegButton.setVisible(false); // enable on admin log–in
        manageUsersButton.setVisible(false);
        buttons.add(raceRegButton, 1, 0);
        buttons.add(manageUsersButton, 2, 0);

        Styles.setGridPadding(buttons, PADDING, PADDING);

        header.setCenter(buttons);

        return header;
    }
}
