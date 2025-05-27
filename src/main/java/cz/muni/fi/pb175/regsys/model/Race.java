package cz.muni.fi.pb175.regsys.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record Race(Long id, String name, LocalDate date, Dog winner, Set<Dog> dogs) {
    /**
     * @param id     id (for DB)
     * @param name   race name; may not be null
     * @param date   date of race
     * @param winner race's winner (is probably null at the time of creation)
     * @param dogs   set of dogs who participated
     */
    public Race(Long id, String name, LocalDate date, Dog winner, Set<Dog> dogs) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.date = date;
        this.winner = winner;
        this.dogs = dogs;
    }

    /**
     * @param id     the unique identifier
     * @param name   the name of the race, must not be null
     * @param date   the date of the race; optional
     * @param winner the winner dog; optional
     */
    public Race(Long id, String name, LocalDate date, Dog winner) {
        this(id, name, date, winner, new HashSet<>());
    }

    /**
     * Constructs a Race without an id.
     *
     * @param name   the name of the race, must not be null
     * @param date   the date of the race, can be null
     * @param winner the winner dog, can be null
     */
    public Race(String name, LocalDate date, Dog winner) {
        this(null, name, date, winner);
    }

    /**
     * Constructs a Race without id and winner.
     *
     * @param name the name of the race, must not be null
     * @param date the date of the race, can be null
     */
    public Race(String name, LocalDate date) {
        this(name, date, null);
    }

    @Override
    public String toString() {
        return "Race{" +
                "name='" + name + '\'' +
                ", date=" + date +
                ", winner=" + winner +
                '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Race race = (Race) object;
        return Objects.equals(name, race.name())
                && Objects.equals(date, race.date())
                && Objects.equals(winner, race.winner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date, winner);
    }
}
