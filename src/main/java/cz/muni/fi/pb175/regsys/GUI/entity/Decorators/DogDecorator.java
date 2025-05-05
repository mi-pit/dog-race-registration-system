package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.model.Dog;
import javafx.util.Pair;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class DogDecorator extends Decorator {
    public DogDecorator(Dog dog) {
        super(String.format("Pes %s (od %s), narozen %s, velikost = %s,",
                dog.name(),
                dog.owner().getName(),
                dog.birthDate().format(DateTimeFormatter.ISO_DATE),
                dog.size().displayName()));

        addPairs(List.of(
                new Pair<>("Jméno", dog.name()),
                new Pair<>("Vlastník", dog.owner().getName()),
                new Pair<>("Datum narození", dog.birthDate().format(DateTimeFormatter.ISO_DATE)),
                new Pair<>("Velikost", dog.size().displayName())
        ));
    }
}
