package cz.muni.fi.pb175.regsys.data;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.DogRepository;
import cz.muni.fi.pb175.regsys.storage.UserBase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class TestDataGenerator {
    private static final Random RNG = new Random();

    private final List<String> personNames = new ArrayList<>();
    private final List<String> dogNames = new ArrayList<>();

    private final UserBase userBase;
    private final DogRepository dogRepo;

    public TestDataGenerator(UserBase users, DogRepository dogs) {
        userBase = Objects.requireNonNull(users, "how can this be null");
        dogRepo = Objects.requireNonNull(dogs, "how can this be null");

        initPersonNames();
        initDogNames();

        for (String name : personNames) {
            userBase.addEntity(new User(name, ""));
        }

        for (String name : dogNames) {
            dogRepo.addEntity(new Dog(name,
                    userBase.getUserFromName(personNames.get(getRandomNumber(0, personNames.size()))),
                    LocalDate.of(
                            getRandomNumber(LocalDate.now().getYear() - 30, LocalDate.now().getYear()),
                            getRandomNumber(1, 13),
                            getRandomNumber(1, 29)),
                    DogSize.values()[getRandomNumber(0, DogSize.values().length)],
                    "Čerňoch"));
        }
    }

    private static int getRandomNumber(int l, int h) {
        return RNG.nextInt(l, h);
    }

    private void initDogNames() {
        dogNames.add("Baryk");
        dogNames.add("Žeryk");
        dogNames.add("Princezna");
        dogNames.add("Pec");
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
