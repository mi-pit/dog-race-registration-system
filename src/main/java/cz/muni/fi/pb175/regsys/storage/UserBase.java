package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.model.User;

import java.util.Collection;
import java.util.Optional;

public class UserBase extends EntityRepository<User> {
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

        return users;
    }

    /**
     * Writes to the 'users.data' file and saves the users data
     */
    public void serialize() {
        serialize(USERS_FILENAME);
    }

    public boolean hasUser(String username) {
        return super.findOne(u -> u.getName().equals(username)).isPresent();
    }

    public Optional<User> getUserFromName(String name) {
        return super.findOne(u -> u.getName().equals(name));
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
