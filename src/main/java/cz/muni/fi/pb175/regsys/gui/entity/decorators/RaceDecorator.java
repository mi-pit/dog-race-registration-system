package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.Race;

import java.time.format.DateTimeFormatter;

import static cz.muni.fi.pb175.regsys.util.StringUtils.toStringNullable;

public class RaceDecorator extends Decorator {
    /**
     * Constructs a {@link RaceDecorator} for the given race.
     *
     * @param race the {@link Race} entity to be decorated
     */
    public RaceDecorator(Race race) {
        super(new String[][]{
                {"Název", "'" + race.name() + "'"},
                {"Datum konání", race.date().format(DateTimeFormatter.ISO_DATE)},
                {"Výherce", toStringNullable(race.winner(), "(není)")}
        });
    }
}
