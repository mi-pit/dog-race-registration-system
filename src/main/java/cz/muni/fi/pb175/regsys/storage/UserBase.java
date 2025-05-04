package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.User;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class UserBase implements Serializable {
    private static final String USERS_FILENAME = ".users.data";

    private final Set<User> users;
    private User currentUser;

    public UserBase() {
        this(new HashSet<>());
    }

    public UserBase(Set<User> users) {
        this.users = users;
        this.currentUser = null;
    }

    /**
     * Reads from the '.users.data' file and saves them in a new Userbase object
     *
     * @return A brand-new object with all the users saved in the data file
     */
    private static UserBase deserialize() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(USERS_FILENAME))) {
            Set<User> users1 = (HashSet<User>) ois.readObject();
            return new UserBase(users1);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println(e.getMessage());
        } finally {
            System.out.println("Deserialized [User]");
        }
        return null;
    }

    public static UserBase load() {
        UserBase users = UserBase.deserialize();
        if (users == null)
            users = new UserBase();

        User admin = new User("Admin", "ADMIN123"); // fixme
        users.addUser(admin);

        return users;
    }

    /**
     * Writes to the 'users.data' file and saves the users data
     */
    public void serialize() {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(USERS_FILENAME))) {
            oos.writeObject(users);
            System.out.println("Serialized [User]");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public String toString() {
        return "UserBase{" +
                "users=" + users +
                ", currentUser=" + currentUser +
                '}';
    }

    public void addUser(User user) {
        this.users.add(user);
    }

    public boolean hasUser(String username) {
        return users.stream().anyMatch(user -> user.getName().equals(username));
    }

    public User getUserFromName(String name) {
        if (!hasUser(name))
            return null;

        return users.stream().filter(user -> user.getName().equals(name)).findFirst().get(); // surely this is fine
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
