package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.Dog;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class DogRepository implements Serializable {
    private static final String DOGS_FILENAME = ".dogs.data";

    private final Set<Dog> dogs;

    public DogRepository() {
        this(new HashSet<>());
    }

    public DogRepository(Set<Dog> dogs) {
        this.dogs = dogs;
    }

    /**
     * Reads from the '.dogs.data' file and saves them in a new {@link DogRepository} object
     *
     * @return A brand-new object with all the dogs saved in the data file
     */
    private static DogRepository deserialize() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(DOGS_FILENAME))) {
            Set<Dog> dogSet = (HashSet<Dog>) ois.readObject();
            return new DogRepository(dogSet);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            System.out.println("Deserialized");
        }
        return null;
    }

    public static DogRepository load() {
        DogRepository dogs = deserialize();
        if (dogs == null)
            dogs = new DogRepository();

        return dogs;
    }

    /**
     * Writes to the '.dogs.data' file and saves the dogs data
     */
    public void serialize() {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(DOGS_FILENAME))) {
            oos.writeObject(dogs);
            System.out.println("Serialized");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String toString() {
        return "DogRepository{" +
                "dogs=" + dogs +
                '}';
    }

    public void addDog(Dog dog) {
        this.dogs.add(dog);
    }

    public boolean hasDog(String name) {
        return dogs.stream().anyMatch(dog -> dog.name().equals(name));
    }

    public Dog getDogFromName(String name) {
        if (!hasDog(name))
            return null;

        Optional<Dog> optDog = dogs.stream().filter(dog -> dog.name().equals(name)).findFirst();
        assert optDog.isPresent();
        return optDog.get();
    }
}
