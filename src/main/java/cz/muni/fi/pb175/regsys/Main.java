package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.GUI.EntityTable;
import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.GUI.entity.Decorators.RaceDecorator;
import cz.muni.fi.pb175.regsys.GUI.entity.EntityWindow;
import cz.muni.fi.pb175.regsys.GUI.forms.DogRegistrationFormDialog;
import cz.muni.fi.pb175.regsys.GUI.forms.LoginFormDialog;
import cz.muni.fi.pb175.regsys.GUI.forms.RaceFormDialog;
import cz.muni.fi.pb175.regsys.Util.StringUtil;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.DogRepository;
import cz.muni.fi.pb175.regsys.storage.RaceRepository;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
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

import static cz.muni.fi.pb175.regsys.Util.StringUtil.toStringNullable;

public class Main extends Application {
    private static final User ADMIN_USER = new User("Admin", "ADMIN123"); // fixme

    private static final String LOGIN_BUTTON_TEXT = "Přihlášení/Registrace";

    private final Button logOutButton = Styles.getHeaderButton("Odhlášení");
    private final Button logInButton = Styles.getHeaderButton(LOGIN_BUTTON_TEXT);
    private final Button raceRegButton = Styles.getHeaderButton("Přidat závod");

    private final Label currentUserLabel = new Label();

    private final ObservableList<Dog> observableDogsList = FXCollections.observableArrayList();
    private final ObservableList<Race> observableRacesList = FXCollections.observableArrayList();

    private UserBase userBase;
    private DogRepository dogRepository; // todo?: make Repository<Dog/...>
    private RaceRepository raceRepository;

    private Dialog<User> loginDialog;
    private Dialog<Dog> dogRegistrationDialog;
    private Dialog<Race> raceCreationDialog;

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
            setUserAgentStylesheet(STYLESHEET_MODENA);
            userBase = UserBase.load();
            dogRepository = DogRepository.load();
            raceRepository = RaceRepository.load();

            // testDataGenerator = new TestDataGenerator(userBase, dogRepository);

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
        raceRegButton.setOnAction(e -> showRaceFormDialog());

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
        TableView<Dog> table = new TableView<>();
        table.setItems(observableDogsList);
        updateDogsTable();

        table.setColumnResizePolicy(e -> false);

        TableColumn<Dog, String> nameColumn = new TableColumn<>("Jméno");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));

        TableColumn<Dog, String> ownerColumn = new TableColumn<>("Vlastník");
        ownerColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().owner().getName()));

        TableColumn<Dog, String> sizeColumn = new TableColumn<>("Velikost");
        sizeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().size().displayName()));

        TableColumn<Dog, String> birthdateColumn = new TableColumn<>("Věk");
        birthdateColumn.setCellValueFactory(
                data -> new SimpleStringProperty(String.valueOf(
                        Period.between(data.getValue().birthDate(), LocalDate.now()).getYears())));

        var cols = table.getColumns();
        cols.add(nameColumn);
        cols.add(ownerColumn);
        cols.add(sizeColumn);
        cols.add(birthdateColumn);

        table.setRowFactory(tv -> {
            TableRow<Dog> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Dog selectedDog = row.getItem();
                    showAlert(Alert.AlertType.INFORMATION, "Informace", selectedDog.toString());
                }
            });
            return row;
        });

        return table;
    }

    // todo: this for dogs table
    TableView<Race> getRacesTable() {
        EntityTable<Race> table = new EntityTable<>(observableRacesList,
                List.of(new Pair<>("Název", Race::getName),
                        new Pair<>("Datum", race -> toStringNullable(race.getDate())),
                        new Pair<>("Výherce", race ->
                                toStringNullable(race.getWinner().orElse(null), "Zatím nikdo"))
                ));
        table.setItems(observableRacesList);
        updateRacesTable();

        table.setOnDoubleClick(race ->
                //Main.showAlert(Alert.AlertType.INFORMATION, "Informace o závodu", race.toString())
                new EntityWindow<>("Závod", new RaceDecorator(race)).showAndWait()
        );

        return table;
    }

    private TabPane setUpTabs() {
        Tab racesTab = new Tab("Závody");
        racesTab.setClosable(false);
        racesTab.setContent(getRacesTable());

        TableView<Dog> dogTable = getDogTable();

        Tab dogsTab = new Tab("Psi");
        dogsTab.setClosable(false);
        dogsTab.setContent(dogTable);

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
        dogRegButton.setOnAction(e -> showDogFormDialog());

        GridPane buttons = new GridPane();
        buttons.add(dogRegButton, 0, 0);

        raceRegButton.setVisible(false); // enable on admin log–in
        buttons.add(raceRegButton, 1, 0);

        Styles.setGridPadding(buttons, Styles.PADDING, Styles.PADDING);

        header.setCenter(buttons);

        return header;
    }
}
