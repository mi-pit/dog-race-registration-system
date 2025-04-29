package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {
    public static void main(String[] args) {
        System.out.println("Hello, world!");
        launch();
    }

    @Override
    public void start(Stage stage) {
        BorderPane layout = new BorderPane();
        layout.setStyle(Styles.getBackgroundColorStyle(Styles.DEF_BACKGROUND_COLOR));

        ScrollPane scroller = new ScrollPane();
        layout.setCenter(scroller);

        Scene scene = new Scene(layout, 1100, 800);
        stage.setTitle("Registrační systém");
        stage.setScene(scene);
        stage.show();
    }
}
