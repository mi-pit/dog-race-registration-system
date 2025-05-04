package cz.muni.fi.pb175.regsys.model;

import java.time.LocalDate;

public class Race {
    private LocalDate date;
    private Dog winner = null;
    // todo


    public Race() {
    }

    public Dog getWinner() {
        return winner;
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
