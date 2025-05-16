package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.util.Objects;

public class User implements Serializable {
    private final String name;
    private final Long id;

    private long passwordHash;

    public User(Long id, String name, long passwordHash) {
        this.id = id;
        this.name = name;
        this.passwordHash = passwordHash;
    }

    public User(String name, String password) {
        this.name = name;
        passwordHash = password.hashCode();
        id = null;
    }

    public User(String name, long passwordHash) {
        this.name = name;
        this.passwordHash = passwordHash;
        id = null;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPasswordHash() {
        return passwordHash;
    }

    public boolean verifyPassword(String password) {
        return passwordHash == password.hashCode();
    }

    public void changePassword(String password) {
        passwordHash = password.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        User user = (User) o;
        return Objects.equals(getName(), user.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName());
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                '}';
    }
}
