package cz.muni.fi.pb175.regsys.GUI;

import cz.muni.fi.pb175.regsys.model.Race;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public class RaceFormDialog extends EntityFormDialog<Race> {
    private static final ButtonType submitButtonType = new ButtonType("Registrovat", ButtonBar.ButtonData.FINISH);

    protected RaceFormDialog() {
        super("Přidat nový závod", "Zadejte údaje",
                new ButtonType[]{submitButtonType, cancelButtonType});

        // todo
    }
}
