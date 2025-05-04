package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.Main;
import cz.muni.fi.pb175.regsys.model.User;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.io.Serializable;
import java.util.Collection;
import java.util.Optional;

public class UserBase extends Repository<User> implements Serializable {
    private static final String USERS_FILENAME = ".users.data";

    private User currentUser;

    private UserBase() {
        super();
    }

    private UserBase(Collection<User> users) {
        super(users);
    }

    public static UserBase load() {
        UserBase users = deserialize(USERS_FILENAME, UserBase::new);
        if (users == null)
            users = new UserBase();

        // FIXME: default admin
        users.addEntity(new User("Admin", "ADMIN123"));

        return users;
    }

    /**
     * Writes to the 'users.data' file and saves the users data
     */
    public void serialize() {
        try {
            serialize(USERS_FILENAME);
        } catch (IOException e) {
            Main.showAlert(Alert.AlertType.ERROR, "Chyba", "Nastala chyba při ukládání dat uživatelů");
        }
    }

    public boolean hasUser(String username) {
        return entities.stream().anyMatch(user -> user.getName().equals(username));
    }

    public User getUserFromName(String name) {
        if (!hasUser(name))
            return null;

        Optional<User> opt = findOne(u -> u.getName().equals(name));
        assert opt.isPresent();
        return opt.get();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    @Override
    public String toString() {
        return "UserBase{" +
                "users=" + entities +
                ", currentUser=" + currentUser +
                '}';
    }
}
