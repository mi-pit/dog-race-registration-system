package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;
import cz.muni.fi.pb175.regsys.storage.repository.DogRepository;
import cz.muni.fi.pb175.regsys.storage.repository.UserRepository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Utility class for generating and seeding test data into the database.
 * It creates users and dogs with randomized attributes from CSV resource files.
 */
public final class TestDataGenerator {
    private static final Random RANDOM = new Random();

    private static final String HUMAN_NAMES_CSV = "/test/human_names.csv";
    private static final String DOG_NAMES_CSV = "/test/dog_names.csv";
    private static final String DOG_RACES_CSV = "/test/dog_races.csv";

    /**
     * Entry point to create schema and populate the database with sample users and dogs.
     *
     * @param args unused command line arguments
     * @throws IOException if reading CSV resources fails
     */
    public static void main(String[] args) throws IOException {
        SQLiteDatabaseManager.createProductionInstance().initSchema();

        UserRepository userRepo = new UserRepository();
        DogRepository dogRepo = new DogRepository();

        addUsers(userRepo);

        List<String> dogNames = readLines(DOG_NAMES_CSV);
        List<String> races = readLines(DOG_RACES_CSV);
        addDogs(dogRepo, userRepo, dogNames, races);
        System.out.println("Test data seeded successfully.");
    }

    /**
     * Reads human names from a CSV in resources and adds Users with a default password.
     */
    private static void addUsers(UserRepository userRepo) throws IOException {
        List<String> names = readLines(HUMAN_NAMES_CSV);
        for (String name : names) {
            if (userRepo.findByName(name) == null) {
                User u = new User(name, "password");
                userRepo.add(u);
            }
        }
    }

    /**
     * Creates Dogs with random owners, dates, sizes, and races from provided lists.
     */
    private static void addDogs(DogRepository dogRepo,
                                UserRepository userRepo,
                                List<String> dogNames,
                                List<String> races) {
        List<User> owners = userRepo.findAll().stream().toList();

        for (String dogName : dogNames) {
            User owner = owners.get(RANDOM.nextInt(owners.size()));
            LocalDate birthDate = LocalDate.now()
                    .minusYears(RANDOM.nextInt(10))
                    .minusDays(RANDOM.nextInt(365));
            DogSize size = DogSize.values()[RANDOM.nextInt(DogSize.values().length)];
            String race = races.get(RANDOM.nextInt(races.size()));

            Dog dog = new Dog(dogName, owner, birthDate, size, race);
            dogRepo.add(dog);
        }
    }

    private static List<String> readLines(String resourcePath) throws IOException {
        InputStream is = TestDataGenerator.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IOException("Resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            return reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .collect(Collectors.toList());
        }
    }
}
