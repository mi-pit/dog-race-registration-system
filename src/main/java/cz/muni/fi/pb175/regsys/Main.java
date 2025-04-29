package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.GUI.LogInDialog;
import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.model.UserBase;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {
    private UserBase userBase;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        userBase = UserBase.load();

        LogInDialog.showLoginDialog(stage, userBase);

        BorderPane layout = new BorderPane();
        layout.setStyle(Styles.getBackgroundColorStyle(Styles.DEF_BACKGROUND_COLOR));

        ScrollPane scroller = new ScrollPane();
        layout.setCenter(scroller);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> userBase.serialize());
    }
}
