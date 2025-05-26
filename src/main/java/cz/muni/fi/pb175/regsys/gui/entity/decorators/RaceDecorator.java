package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.Race;
import cz.muni.fi.pb175.regsys.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class RaceDecorator extends Decorator {
    /**
     * Constructs a {@link RaceDecorator} for the given race.
     *
     * @param race the {@link Race} entity to be decorated
     */
    public RaceDecorator(Race race) {
        super(Map.of(
                "Název", "'" + race.name() + "'",
                "Datum konání", race.date().format(DateTimeFormatter.ISO_DATE),
                "Výherce", StringUtils.getRaceWinnerString(race),
                "Účastníci", getListString(race)
        ));
    }

    private static String getListString(Race race) {
        return String.join("\n", race.dogs().stream().map(StringUtils::getDogNameWithOwner).toList());
    }
}
