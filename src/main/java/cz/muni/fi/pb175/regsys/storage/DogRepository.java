package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.model.User;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public class DogRepository extends Repository<Dog> implements Serializable {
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
        try {
            serialize(DOGS_FILENAME);
        } catch (IOException e) {
            Main.showAlert(Alert.AlertType.ERROR, "Chyba", "Nastala chyba při ukládání dat psů");
        }
    }

    @Override
    public String toString() {
        return "DogRepository{" +
                "dogs=" + entities +
                '}';
    }

    public boolean hasDog(String name, User owner) {
        // fixme: match all attributes
        return entities.stream().anyMatch(dog -> dog.name().equals(name) && dog.owner().equals(owner));
    }

    public Dog getDog(String name, User owner, DogSize size, LocalDate birthDate) {
        if (!hasDog(name, owner))
            return null;

        Optional<Dog> optDog = findOne(dog -> dog.name().equals(name)
                && dog.owner().equals(owner)
                && dog.size() == size
                && dog.birthDate().equals(birthDate));
        assert optDog.isPresent();
        return optDog.get();
    }
}
