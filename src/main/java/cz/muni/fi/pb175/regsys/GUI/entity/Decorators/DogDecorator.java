package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.model.Dog;

import java.time.format.DateTimeFormatter;

public class DogDecorator extends Decorator {
    public DogDecorator(Dog dog) {
        super(new String[][]{
                {"Jméno", dog.name()},
                {"Vlastník", dog.owner().getName()},
                {"Datum narození", dog.birthDate().format(DateTimeFormatter.ISO_DATE)},
                {"Velikost", dog.size().displayName()},
                {"Rasa", dog.race()}
        });
    }
}
