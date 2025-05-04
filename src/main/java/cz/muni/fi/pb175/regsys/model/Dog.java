package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public record Dog(String name, User owner, LocalDate birthDate, DogSize size) implements Serializable {
    public Dog(String name, User owner, LocalDate birthDate, DogSize size) {
        this.name = Objects.requireNonNull(name, "Name must not be null");
        this.owner = Objects.requireNonNull(owner, "Owner must not be null");
        this.birthDate = birthDate;
        this.size = Objects.requireNonNull(size, "Size must not be null");
    }
}
