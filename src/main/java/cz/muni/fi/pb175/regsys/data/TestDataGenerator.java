package cz.muni.fi.pb175.regsys.data;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.UserBase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class TestDataGenerator {
    private final List<String> personNames = new ArrayList<>();
    private final List<String> dogNames = new ArrayList<>();

    private final UserBase userBase;

    public TestDataGenerator(UserBase users) {
        userBase = Objects.requireNonNull(users, "how can this be null");

        initPersonNames();
        initDogNames();

        for (String name : personNames) {
            userBase.addUser(new User(name, ""));
        }
    }

    private void initDogNames() {
        dogNames.add("Baryk");
        dogNames.add("Žeryk");
        dogNames.add("Princezna");
        dogNames.add("Pec");
    }

    public Dog getDog() {
        return new Dog(dogNames.get(new Random().nextInt(0, dogNames.size())),
                userBase.getUserFromName(personNames.get(new Random().nextInt(0, personNames.size()))),
                null);
    }

    public List<Dog> getDogs(int count) {
        List<Dog> ls = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ls.add(getDog());
        }

        return ls;
    }

    private void initPersonNames() {
        personNames.add("Karel Matýšek");
        personNames.add("Karel Vana");
        personNames.add("Kája Mařík");
        personNames.add("KHL");
        personNames.add("Lordiiik12");
        personNames.add("Tlusťoch");
    }
}
