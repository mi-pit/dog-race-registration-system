package cz.muni.fi.pb175.regsys.gui.entity;

import cz.muni.fi.pb175.regsys.gui.EntityTable;
import cz.muni.fi.pb175.regsys.gui.entity.decorators.Decorator;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Map;
import java.util.Objects;

import static cz.muni.fi.pb175.regsys.gui.Styles.IMAGE_SIZE;
import static cz.muni.fi.pb175.regsys.gui.Styles.PADDING;

public class EntityWindow extends Alert {
    public static final ButtonType ADD_DOG_TO_RACE = new ButtonType("Přihlásit psa");

    private static final String DOG_IMAGE_URL = "dog-paw.png";
    private static final ImageView DOG_IMAGE_VIEW = getImageView(DOG_IMAGE_URL);

    private static final String RACE_IMAGE_URL = "race.png";
    private static final ImageView RACE_IMAGE_VIEW = getImageView(RACE_IMAGE_URL);

    private static final Map<Entity, ImageView> ENTITY_TO_IMAGE =
            Map.of(Entity.DOG, DOG_IMAGE_VIEW,
                    Entity.RACE, RACE_IMAGE_VIEW,
                    Entity.USER, new ImageView());

    /**
     * Constructs an information dialog window displaying details of the specified entity.
     *
     * @param entityName the title and name of the entity shown in the dialog
     * @param decorator  the decorator that provides the detailed content for the entity
     * @param entity     {@link Entity} used to determine the icon shown
     */
    public EntityWindow(String entityName, Decorator decorator, Entity entity) {
        super(AlertType.INFORMATION);

        DialogPane dialogPane = getDialogPane();
        dialogPane.getStylesheets().add(
                Objects.requireNonNull(EntityTable.class.getResource("/dark-style.css")).toExternalForm());

        setTitle(entityName);

        setHeaderText(null);
        setGraphic(ENTITY_TO_IMAGE.get(entity));

        dialogPane.setPadding(new Insets(PADDING * 2));
        dialogPane.setContent(decorator.getDecoratedWindow());

        if (entity == Entity.RACE) {
            getButtonTypes().add(ADD_DOG_TO_RACE);
        }
    }

    private static ImageView getImageView(String url) {
        Image img = new Image(url, IMAGE_SIZE, IMAGE_SIZE, true, true);
        return new ImageView(img);
    }

    /**
     * Enumeration of supported entity types for display in the window.
     */
    public enum Entity {DOG, RACE, USER}
}
