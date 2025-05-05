package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.model.Race;
import javafx.util.Pair;

import java.time.format.DateTimeFormatter;
import java.util.List;

import static cz.muni.fi.pb175.regsys.Util.StringUtil.toStringNullable;

public class RaceDecorator extends Decorator {
    public RaceDecorator(Race race) {
        super(String.format("Závod %s, pořádaný %s, Výherce: %s",
                "'" + race.getName() + "'",
                race.getDate().format(DateTimeFormatter.ISO_DATE),
                toStringNullable(race.getWinner().orElse(null), "(není)")));

        addPairs(List.of(
                new Pair<>("Název", "'" + race.getName() + "'"),
                new Pair<>("Datum konání", race.getDate().format(DateTimeFormatter.ISO_DATE)),
                new Pair<>("Výherce", toStringNullable(race.getWinner().orElse(null), "(není)"))
        ));
    }
}
