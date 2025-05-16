package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.util.Objects;

public record User(Long id, String name, long passwordHash) implements Serializable {
    public User(Long id, String name, long passwordHash) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.passwordHash = passwordHash;
        if (passwordHash == 0)
            System.out.printf("Suspicious password hash: %d", passwordHash);
    }

    public User(String name, String password) {
        this(null, name, password.hashCode());
    }

    public User(String name, long passwordHash) {
        this(null, name, passwordHash);
    }

    public boolean verifyPassword(String password) {
        return passwordHash == password.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        User user = (User) o;
        return Objects.equals(name, user.name());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                '}';
    }
}
