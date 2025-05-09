package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.Dog;

import java.util.Collection;

public class DogRepository extends EntityRepository<Dog> {
    private static final String DOGS_FILENAME = ".dogs.data";

    private DogRepository() {
        super();
    }

    private DogRepository(Collection<Dog> dogs) {
        super(dogs);
    }

    public static DogRepository load() {
        DogRepository dogs = deserialize(DOGS_FILENAME, DogRepository::new);
        if (dogs == null)
            dogs = new DogRepository();

        return dogs;
    }

    /**
     * Writes to the '.dogs.data' file and saves the dogs data
     */
    public void serialize() {
        serialize(DOGS_FILENAME);
    }
}
