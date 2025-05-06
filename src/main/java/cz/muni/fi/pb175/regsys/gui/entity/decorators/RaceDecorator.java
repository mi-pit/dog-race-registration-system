package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.Race;

import java.time.format.DateTimeFormatter;

import static cz.muni.fi.pb175.regsys.util.StringUtil.toStringNullable;

public class RaceDecorator extends Decorator {
    public RaceDecorator(Race race) {
        super(new String[][]{
                {"Název", "'" + race.getName() + "'"},
                {"Datum konání", race.getDate().format(DateTimeFormatter.ISO_DATE)},
                {"Výherce", toStringNullable(race.getWinner().orElse(null), "(není)")}
        });
    }
}
