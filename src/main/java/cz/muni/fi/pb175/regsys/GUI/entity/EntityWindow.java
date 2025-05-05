package cz.muni.fi.pb175.regsys.GUI.entity;

import cz.muni.fi.pb175.regsys.GUI.entity.Decorators.Decorator;
import javafx.scene.control.Alert;

public class EntityWindow<T> extends Alert {
    public EntityWindow(String entityName, Decorator<T> decorator) {
        super(AlertType.INFORMATION);

        setTitle(entityName);
        getDialogPane().setContent(decorator.getDecoratedWindow());
    }
}
