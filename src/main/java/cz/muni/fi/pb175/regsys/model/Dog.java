package cz.muni.fi.pb175.regsys.model;

import java.time.LocalDate;
import java.util.Objects;

public class Dog { // todo? record
    private String name;
    private LocalDate birthDate;

    private Person owner;

    public Dog(String name, Person owner, LocalDate birthDate) {
        this.name = Objects.requireNonNull(name, "Name must not be null");
        this.owner = Objects.requireNonNull(owner, "Owner must not be null");
        this.birthDate = birthDate;
    }

    public Person getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
}
