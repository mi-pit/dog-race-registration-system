package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class User implements Serializable {
    private final String name;
    private final LocalDate registrationDate;

    private long passwordHash;

    public User(String name, String password) {
        this.name = name;
        passwordHash = password.hashCode(); // todo?: proper security

        registrationDate = LocalDate.now();
    }

    public String getName() {
        return name;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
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
