package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Race implements Serializable {
    private String name;        // May not be null
    private LocalDate date;     // May be null, usually isn't
    private Dog winner = null;  // Is usually null

    public Race(String name, LocalDate date) {
        this.name = Objects.requireNonNull(name, "Race name must not be null");
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Optional<Dog> getWinner() {
        return Optional.ofNullable(winner);
    }

    public void setWinner(Dog winner) {
        this.winner = winner;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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
        return Objects.equals(getName(), race.getName())
                && Objects.equals(getDate(), race.getDate())
                && Objects.equals(getWinner(), race.getWinner());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getDate(), getWinner());
    }
}
