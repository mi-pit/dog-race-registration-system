package cz.muni.fi.pb175.regsys.model;

public enum DogSize {
    SMALL, MEDIUM, LARGE;

    /**
     * Returns a short display name for the dog size.
     *
     * @return the first letter of the enum name
     */
    public String displayName() {
        return name().substring(0, 1);
    }

    @Override
    public String toString() {
        return displayName();
    }
}
