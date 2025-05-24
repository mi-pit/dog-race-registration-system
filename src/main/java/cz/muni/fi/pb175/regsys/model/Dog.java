package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import static java.util.Objects.requireNonNull;

public record Dog(Long id,
                  String name, User owner, LocalDate birthDate,
                  DogSize size, String race) implements Serializable {

    /**
     * Constructs a new {@code Dog} without an ID (typically for new, unsaved entities).
     *
     * @param name      the name of the dog (must not be null)
     * @param owner     the owner of the dog (must not be null)
     * @param birthDate the birthdate of the dog (must not be null)
     * @param size      the size of the dog (must not be null)
     * @param race      the breed/race of the dog (must not be null)
     */
    public Dog(String name, User owner, LocalDate birthDate, DogSize size, String race) {
        this(null, name, owner, birthDate, size, race);
    }

    /**
     * Constructs a new {@code Dog} with all properties, including ID.
     *
     * @param id        the ID of the dog, or {@code null} if not yet assigned
     * @param name      the name of the dog (must not be null)
     * @param owner     the owner of the dog (must not be null)
     * @param birthDate the birthdate of the dog (must not be null)
     * @param size      the size of the dog (must not be null)
     * @param race      the breed/race of the dog (must not be null)
     */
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
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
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
