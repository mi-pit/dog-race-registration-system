package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import javafx.scene.layout.Pane;

public interface Decorator<T> {
    String getDecoratedString();

    Pane getDecoratedWindow();
}
