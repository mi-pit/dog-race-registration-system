package cz.muni.fi.pb175.regsys.gui.forms;

import javafx.scene.control.ButtonType;

public class EntityModificationDialog<T> extends EntityFormDialog<T> {

    protected EntityModificationDialog() {
        super("title", "header", new ButtonType[0]);
    }
}
