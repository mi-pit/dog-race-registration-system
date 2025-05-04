package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.Race;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.util.Collection;

public class RaceRepository extends Repository<Race> {
    private static final String RACES_FILENAME = ".races.data";

    private RaceRepository() {
        super();
    }

    private RaceRepository(Collection<Race> races) {
        super(races);
    }

    public static RaceRepository load() {
        RaceRepository races = deserialize(RACES_FILENAME, RaceRepository::new);
        if (races == null)
            races = new RaceRepository();

        return races;
    }

    public void serialize() {
        try {
            serialize(RACES_FILENAME);
        } catch (IOException e) {
            Main.showAlert(Alert.AlertType.ERROR, "Chyba", "Nastala chyba při ukládání dat o závodech");
        }
    }
}
