package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public record Race(Long id, String name, LocalDate date, Dog winner) implements Serializable {
    public Race(Long id, String name, LocalDate date, Dog winner) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.date = date;
        this.winner = winner;
    }

    public Race(String name, LocalDate date, Dog winner) {
        this(null, name, date, winner);
    }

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
        if (this == object)
            return true;
        if (object == null || getClass() != object.getClass())
            return false;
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
