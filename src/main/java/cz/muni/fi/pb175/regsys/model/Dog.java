package cz.muni.fi.pb175.regsys.model;

import java.time.LocalDate;
import java.util.Objects;

public record Dog(String name, User owner, LocalDate birthDate) {
    public Dog(String name, User owner, LocalDate birthDate) {
        this.name = Objects.requireNonNull(name, "Name must not be null");
        this.owner = Objects.requireNonNull(owner, "Owner must not be null");
        this.birthDate = birthDate;
    }
}
