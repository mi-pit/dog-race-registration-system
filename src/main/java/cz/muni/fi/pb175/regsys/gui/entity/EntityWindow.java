package cz.muni.fi.pb175.regsys.gui.entity;

import cz.muni.fi.pb175.regsys.gui.entity.decorators.Decorator;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class EntityWindow extends Alert {
    private static final String DOG_IMAGE_URL = "dog-paw.png";
    private static final Image DOG_IMAGE = new Image(DOG_IMAGE_URL, 30, 30, true, true);
    private static final ImageView DOG_IMAGE_VIEW = new ImageView(DOG_IMAGE);

/*    private static final String RACE_IMAGE_URL = "race.png";
    private static final Image RACE_IMAGE = new Image(RACE_IMAGE_URL, 30, 30, true, true);
    private static final ImageView RACE_IMAGE_VIEW = new ImageView(RACE_IMAGE); */

    public EntityWindow(String entityName, Decorator decorator) {
        super(AlertType.INFORMATION);

        setTitle(entityName);

        setHeaderText(entityName);
        setGraphic(DOG_IMAGE_VIEW);

        getDialogPane().setContent(decorator.getDecoratedWindow());
    }
}
