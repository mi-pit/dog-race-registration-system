package cz.muni.fi.pb175.regsys.model;

public enum DogSize {
    SMALL, MEDIUM, LARGE;

    public String displayName() {
        return name().substring(0, 1);
    }

    @Override
    public String toString() {
        return displayName();
    }
}
