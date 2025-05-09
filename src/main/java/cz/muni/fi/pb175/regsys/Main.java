package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.gui.EntityTable;
import cz.muni.fi.pb175.regsys.gui.Styles;
import cz.muni.fi.pb175.regsys.gui.entity.EntityWindow;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.DogDecorator;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.RaceDecorator;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.UserDecorator;
import cz.muni.fi.pb175.regsys.gui.forms.DogRegistrationFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.LoginFormDialog;
import cz.muni.fi.pb175.regsys.gui.forms.RaceFormDialog;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.DogRepository;
import cz.muni.fi.pb175.regsys.storage.RaceRepository;
import cz.muni.fi.pb175.regsys.storage.UserBase;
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

import static cz.muni.fi.pb175.regsys.util.StringUtil.toStringNullable;

public class Main extends Application {
    /* TODO?
        context menus, tooltips */

    private static final User ADMIN_USER = new User("Admin", "ADMIN123"); // fixme

    private static final String LOGIN_BUTTON_TEXT = "Přihlášení/Registrace";

    private final Button logOutButton = Styles.getHeaderButton("Odhlášení");
    private final Button logInButton = Styles.getHeaderButton(LOGIN_BUTTON_TEXT);
    private final Button dogRegButton = Styles.getHeaderButton("Zaregistrovat psa");
    private final Button raceRegButton = Styles.getHeaderButton("Přidat závod");
    private final Button manageUsersButton = Styles.getHeaderButton("Spravovat uživatelské účty");

    private final Label currentUserLabel = new Label();

    private final ObservableList<Dog> observableDogsList = FXCollections.observableArrayList();
    private final ObservableList<Race> observableRacesList = FXCollections.observableArrayList();

    private UserBase userBase;
    private DogRepository dogRepository; // todo?: make Repository<Dog/...>
    private RaceRepository raceRepository;

    private Dialog<User> loginDialog;
    private Dialog<Dog> dogRegistrationDialog;
    private Dialog<Race> raceCreationDialog;
    private Dialog<User> userManagementDialog;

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
        userBase.setCurrentUser(newCurrentUser);
        if (userBase.getCurrentUser() != null) {
            currentUserLabel.setText(userBase.getCurrentUser().getName());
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
        Optional<User> user = loginDialog.showAndWait();
        user.ifPresent(this::setCurrentUser);
    }

    private void showDogFormDialog() {
        if (userBase.getCurrentUser() == null) {
            showAlert(Alert.AlertType.INFORMATION, "Registrace",
                    "Pro registraci psa se musíte přihlásit");
            return;
        }
        Optional<Dog> maybeDog = dogRegistrationDialog.showAndWait();
        maybeDog.ifPresent(d -> {
            dogRepository.addEntity(d);
            updateDogsTable();
        });
    }

    private void showRaceFormDialog() {
        Optional<Race> maybeRace = raceCreationDialog.showAndWait();
        maybeRace.ifPresent(e -> {
            raceRepository.addEntity(e);
            updateRacesTable();
        });
    }

    @Override
    public void start(Stage stage) {
        try {
            userBase = UserBase.load();
            dogRepository = DogRepository.load();
            raceRepository = RaceRepository.load();

            loginDialog = new LoginFormDialog(userBase);
            dogRegistrationDialog = new DogRegistrationFormDialog(userBase);
            raceCreationDialog = new RaceFormDialog();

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
        dogRegButton.setOnAction(e -> showDogFormDialog());
        raceRegButton.setOnAction(e -> showRaceFormDialog());
        manageUsersButton.setOnAction(e -> {
            Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmationAlert.setTitle("Uživatelé");
            confirmationAlert.setWidth(500);

            final EntityTable<User> table = new EntityTable<>(
                    FXCollections.observableArrayList(userBase.getEntities()),
                    List.of(new Pair<>("Jméno", User::getName))
            );
            table.setOnDoubleClick(user ->
                    new EntityWindow("Uživatel", new UserDecorator(user), EntityWindow.Entity.USER).show());

            confirmationAlert.getDialogPane().setContent(table);
            confirmationAlert.show();
        });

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
            userBase.serialize();
            dogRepository.serialize();
            raceRepository.serialize();
        });
    }

    private void updateDogsTable() {
        observableDogsList.setAll(dogRepository.getEntities());
    }

    private void updateRacesTable() {
        observableRacesList.setAll(raceRepository.getEntities());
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
            if (!clicked.owner().equals(userBase.getCurrentUser())) {
                new EntityWindow("Pes", new DogDecorator(clicked), EntityWindow.Entity.DOG).showAndWait();
                return;
            }

            Dialog<Dog> dialog = new DogRegistrationFormDialog(clicked);
            Optional<Dog> maybeDog = dialog.showAndWait();
            if (maybeDog.isEmpty())
                return;

            dogRepository.removeEntity(clicked::equals);
            dogRepository.addEntity(maybeDog.get());
            updateDogsTable();
        });

        return table;
    }

    private TableView<Race> getRacesTable() {
        EntityTable<Race> table = new EntityTable<>(observableRacesList,
                List.of(new Pair<>("Název", Race::getName),
                        new Pair<>("Datum", race -> toStringNullable(race.getDate())),
                        new Pair<>("Výherce", race ->
                                toStringNullable(race.getWinner().orElse(null), "Zatím nikdo"))
                ));
        table.setItems(observableRacesList);
        updateRacesTable();

        table.setOnDoubleClick(clicked -> {
            if (userBase.getCurrentUser() == null || !userBase.getCurrentUser().equals(ADMIN_USER)) {
                new EntityWindow("Závod", new RaceDecorator(clicked), EntityWindow.Entity.RACE)
                        .showAndWait();
                return;
            }

            Dialog<Race> dialog = new RaceFormDialog(clicked);
            Optional<Race> maybeRace = dialog.showAndWait();
            if (maybeRace.isEmpty())
                return;

            raceRepository.removeEntity(clicked::equals);
            raceRepository.addEntity(maybeRace.get());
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
