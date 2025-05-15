package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import static java.util.Objects.requireNonNull;

public record Dog(Long id,
                  String name, User owner, LocalDate birthDate,
                  DogSize size, String race) implements Serializable {
    public Dog(String name, User owner, LocalDate birthDate, DogSize size, String race) {
        this(null, name, owner, birthDate, size, race);
    }

    public Dog(Long id, String name, User owner, LocalDate birthDate, DogSize size, String race) {
        this.id = id;
        this.name = requireNonNull(name);
        this.owner = requireNonNull(owner);
        this.birthDate = requireNonNull(birthDate);
        this.size = requireNonNull(size);
        this.race = requireNonNull(race);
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
