package cz.muni.fi.pb175.regsys.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Race {
    private String name;
    private LocalDate date;
    private Dog winner = null;
    // todo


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
}
