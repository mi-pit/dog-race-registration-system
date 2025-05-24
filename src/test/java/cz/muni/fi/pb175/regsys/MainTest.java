package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.model.User;
import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;
import cz.muni.fi.pb175.regsys.storage.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class MainTest {
    public static final String DB_FILE = ".test-data.db";
    private static final List<String> LIST_OF_NAMES = List.of("Karel", "Pinďa", "Bobík", "Fifinka", "Mišpulín");

    @Test
    void testDatabase() {
        SQLiteDatabaseManager.createInstance(DB_FILE).initSchema();
        UserRepository users = new UserRepository(DB_FILE);
        assertThat(users).isNotNull();

        assertThat(users.findAll()).isEmpty();

        for (String name : LIST_OF_NAMES) {
            assertThat(users.findByName(name)).isNull();

            users.add(new User(name, "password"));
        }

        for (String name : LIST_OF_NAMES) {
            User user = users.findByName(name);
            assertThat(user).isNotNull();
            assertThat(user.name()).isEqualTo(name);
        }

        final String removed = LIST_OF_NAMES.getFirst();
        users.deleteById(users.findByName(removed).id());
        assertThat(users.findByName(removed)).isNull();

        try {
            Files.delete(Path.of(DB_FILE));
        } catch (IOException e) {
            e.printStackTrace();
            assertThat(false).isTrue();
        }
    }

    @Test
    void userVerification() {
        final String password = "abc";
        final User user = new User("Karel", password);
        assertThat(user.verifyPassword(password)).isTrue();

        for (String pwd : List.of("", "aaa", "123", "abc ", " abc", "a b c", "\"abc\"")) {
            assertThat(user.verifyPassword(pwd)).isFalse();
        }

        final User user2 = new User("Karel Dva", user.passwordHash());
        assertThat(user2.verifyPassword(password)).isFalse();
        assertThat(user2.verifyPassword(user.passwordHash())).isTrue();
    }
}
