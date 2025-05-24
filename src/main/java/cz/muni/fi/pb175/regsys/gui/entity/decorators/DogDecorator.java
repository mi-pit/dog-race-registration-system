package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.Dog;

import java.time.format.DateTimeFormatter;

public class DogDecorator extends Decorator {
    /**
     * Constructs a {@link DogDecorator} for the given dog.
     *
     * @param dog the {@link Dog} entity to be decorated
     */
    public DogDecorator(Dog dog) {
        super(new String[][]{
                {"Jméno", dog.name()},
                {"Vlastník", dog.owner().name()},
                {"Datum narození", dog.birthDate().format(DateTimeFormatter.ISO_DATE)},
                {"Velikost", dog.size().displayName()},
                {"Rasa", dog.race()}
        });
    }
}
