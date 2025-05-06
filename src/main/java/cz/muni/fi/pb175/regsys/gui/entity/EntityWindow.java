package cz.muni.fi.pb175.regsys.gui.entity;

import cz.muni.fi.pb175.regsys.gui.entity.decorators.Decorator;
import javafx.scene.control.Alert;

public class EntityWindow extends Alert {
    public EntityWindow(String entityName, Decorator decorator) {
        super(AlertType.INFORMATION);

        setTitle(entityName);
        setHeaderText(entityName);
        getDialogPane().setContent(decorator.getDecoratedWindow());
    }
}
