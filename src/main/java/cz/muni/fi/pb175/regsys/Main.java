package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.gui.EntityTable;
import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.gui.entity.EntityWindow;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.DogDecorator;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.RaceDecorator;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.UserDecorator;
import cz.muni.fi.pb175.regsys.gui.forms.DogFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.LoginFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.RaceFormDialog;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;
import cz.muni.fi.pb175.regsys.storage.repository.DogRepository;
import cz.muni.fi.pb175.regsys.storage.repository.RaceRepository;
import cz.muni.fi.pb175.regsys.storage.repository.UserRepository;
import cz.muni.fi.pb175.regsys.util.StringUtil;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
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

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

import static cz.muni.fi.pb175.regsys.gui.Styles.getHeaderButton;
import static cz.muni.fi.pb175.regsys.util.StringUtil.toStringNullable;

public class Main extends Application {
    /* TODO?
        context menus, tooltips */

    private static final User ADMIN_USER = new User("Admin", "ADMIN123");

    private static final String LOGIN_BUTTON_TEXT = "Přihlášení/Registrace";

    private final Button logOutButton = getHeaderButton("Odhlášení");
    private final Button logInButton = getHeaderButton(LOGIN_BUTTON_TEXT);
    private final Button dogRegButton = getHeaderButton("Zaregistrovat psa");
    private final Button raceRegButton = getHeaderButton("Přidat závod");
    private final Button manageUsersButton = getHeaderButton("Spravovat uživatelské účty");

    private final Label currentUserLabel = new Label();

    private final ObservableList<Dog> observableDogsList = FXCollections.observableArrayList();
    private final ObservableList<Race> observableRacesList = FXCollections.observableArrayList();

    private UserRepository userBase;
    private DogRepository dogRepository;
    private RaceRepository raceRepository;

    private User currentUser = null;

    public static void main(String[] args) {
        launch();
    }

    public static void showExceptionAlert(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Chyba");
        alert.setHeaderText("Výjimka v hlavním okně aplikace");

        TextArea textArea = new TextArea(StringUtil.getExceptionStackTrace(e));
        textArea.setEditable(false);
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefWidth(textArea.getPrefWidth());
        alert.showAndWait();
    }

    public static void showAlert(Alert.AlertType type, String title, String message) {
        System.out.printf("Showing alert type=%s, title='%s', message='%s'\n", type.name(), title, message);
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.showAndWait();
    }

    private void setCurrentUser(User newCurrentUser) {
        currentUser = newCurrentUser;
        if (currentUser != null) {
            currentUserLabel.setText(currentUser.getName());
            logOutButton.setDisable(false);
            logInButton.setText("Změnit uživatele");
        } else {
            currentUserLabel.setText("");
            logOutButton.setDisable(true);
            logInButton.setText(LOGIN_BUTTON_TEXT);
        }
        raceRegButton.setVisible(ADMIN_USER.equals(newCurrentUser));
        manageUsersButton.setVisible(ADMIN_USER.equals(newCurrentUser));
    }

    private void showLoginDialog() {
        new LoginFormDialog(userBase).showAndWait().ifPresent(this::setCurrentUser);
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
            dogRepository.deleteByName(d.name());
            dogRepository.add(d);
        });
        updateDogsTable();
    }

    private void showRaceFormDialog() {
        new RaceFormDialog().showAndWait().ifPresent(e -> {
            raceRepository.add(e);
            updateRacesTable();
        });
    }

    private void showUserManagementDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Uživatelé");
        alert.setWidth(1000);

        final EntityTable<User> table = new EntityTable<>(
                FXCollections.observableArrayList(userBase.findAll()),
                List.of(new Pair<>("Jméno", User::getName))
        );
        table.setOnDoubleClick(user ->
                new EntityWindow("Uživatel", new UserDecorator(user), EntityWindow.Entity.USER).show());

        alert.getDialogPane().setContent(table);
        alert.show();
    }

    @Override
    public void start(Stage stage) {
        try {
            SQLiteDatabaseManager.createProductionInstance().initSchema();

            // 2) Construct DAOs
            userBase = new UserRepository();
            dogRepository = new DogRepository();
            raceRepository = new RaceRepository();

            // 3) Load initial data into your ObservableList
            observableDogsList.setAll(dogRepository.findAll());

            setCurrentUser(null);
            showMainStage(stage);
        } catch (Exception e) {
            e.printStackTrace();
            showExceptionAlert(e);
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
        dogRegButton.setOnAction(e -> showDogFormDialog(null));
        raceRegButton.setOnAction(e -> showRaceFormDialog());
        manageUsersButton.setOnAction(e -> showUserManagementDialog());

        BorderPane layout = new BorderPane();
        layout.setStyle(Styles.getColorStyle(Styles.StyleGround.BACK, Styles.DEF_BACKGROUND_COLOR));

        Pane header = setUpHeader();
        layout.setTop(header);

        TabPane tabPane = setUpTabs();
        // TODO: move "Add Dog/Race" buttons here somewhere (center)
        layout.setCenter(tabPane);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setTitle("Opustit");
            a.setHeaderText("Jste si jisti?");
            a.setGraphic(new Label("?"));

            Optional<ButtonType> ob = a.showAndWait();
            ob.ifPresent(type -> {
                if (type != ButtonType.OK)
                    e.consume();
            });
        });
    }

    private void updateDogsTable() {
        observableDogsList.setAll(dogRepository.findAll());
    }

    private void updateRacesTable() {
        observableRacesList.setAll(raceRepository.findAll());
    }

    private TableView<Dog> getDogTable() {
        EntityTable<Dog> table = new EntityTable<>(observableDogsList,
                List.of(
                        new Pair<>("Jméno", Dog::name),
                        new Pair<>("Vlastník", dog -> dog.owner().getName()),
                        new Pair<>("Velikost", dog -> dog.size().displayName()),
                        new Pair<>("Rasa", Dog::race),
                        new Pair<>("Věk", dog -> String.valueOf(
                                Period.between(dog.birthDate(), LocalDate.now()).getYears()))
                )
        );
        updateDogsTable();

        table.setOnDoubleClick(clicked -> {
            if (!clicked.owner().equals(currentUser)) {
                new EntityWindow("Pes", new DogDecorator(clicked), EntityWindow.Entity.DOG).showAndWait();
                return;
            }

            showDogFormDialog(clicked);
        });

        return table;
    }

    private TableView<Race> getRacesTable() {
        EntityTable<Race> table = new EntityTable<>(observableRacesList,
                List.of(new Pair<>("Název", Race::name),
                        new Pair<>("Datum", race -> toStringNullable(race.date())),
                        new Pair<>("Výherce", race -> toStringNullable(race.winner(), "Zatím nikdo"))
                ));
        table.setItems(observableRacesList);
        updateRacesTable();

        table.setOnDoubleClick(clicked -> {
            if (currentUser == null || !currentUser.equals(ADMIN_USER)) {
                new EntityWindow("Závod", new RaceDecorator(clicked), EntityWindow.Entity.RACE)
                        .showAndWait();
                return;
            }

            Dialog<Race> dialog = new RaceFormDialog(clicked);
            Optional<Race> maybeRace = dialog.showAndWait();
            if (maybeRace.isEmpty())
                return;

            raceRepository.deleteIfPresent(clicked);
            raceRepository.add(maybeRace.get());
            updateRacesTable();
        });

        return table;
    }

    private TabPane setUpTabs() {
        final Tab dogsTab = new Tab("Psi");
        dogsTab.setClosable(false);
        dogsTab.setContent(getDogTable());

        final Tab racesTab = new Tab("Závody");
        racesTab.setClosable(false);
        racesTab.setContent(getRacesTable());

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

        GridPane buttons = new GridPane();
        buttons.add(dogRegButton, 0, 0);

        raceRegButton.setVisible(false); // enable on admin log–in
        manageUsersButton.setVisible(false);
        buttons.add(raceRegButton, 1, 0);
        buttons.add(manageUsersButton, 2, 0);

        Styles.setGridPadding(buttons, Styles.PADDING, Styles.PADDING);

        header.setCenter(buttons);

        return header;
    }
}
