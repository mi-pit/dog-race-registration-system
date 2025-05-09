package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.Race;

import java.util.Collection;

public class RaceRepository extends EntityRepository<Race> {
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
        serialize(RACES_FILENAME);
    }
}
