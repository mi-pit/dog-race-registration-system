package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public record Dog(String name, User owner, LocalDate birthDate,
                  DogSize size, String race) implements Serializable {
    // TODO: Dog race
    public Dog(String name, User owner, LocalDate birthDate, DogSize size, String race) {
        this.name = Objects.requireNonNull(name, "Name must not be null");
        this.owner = Objects.requireNonNull(owner, "Owner must not be null");
        this.birthDate = Objects.requireNonNull(birthDate, "Birth date must not be null");
        this.size = Objects.requireNonNull(size, "Size must not be null");
        this.race = Objects.requireNonNull(race);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object)
            return true;
        if (object == null || getClass() != object.getClass())
            return false;
        Dog dog = (Dog) object;
        return Objects.equals(name, dog.name)
                && Objects.equals(owner, dog.owner)
                && Objects.equals(birthDate, dog.birthDate)
                && size == dog.size
                && Objects.equals(race, dog.race);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, owner, birthDate, size, race);
    }
}
