package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import cz.muni.fi.pb175.regsys.model.Race;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.util.Pair;

import java.time.format.DateTimeFormatter;
import java.util.List;

import static cz.muni.fi.pb175.regsys.Util.StringUtil.toStringNullable;

public class RaceDecorator implements Decorator<Race> {
    private final String repr;
    private final GridPane pane;
    private int gridIncr = 0;

    public RaceDecorator(Race race) {
        final String name = "'" + race.getName() + "'";
        final String date = race.getDate().format(DateTimeFormatter.ISO_DATE);
        final String winner = toStringNullable(race.getWinner().orElse(null), "(není)");
        repr = String.format("Závod %s, pořádaný %s, Výherce: %s", name, date, winner);

        Styles.setGridPadding(pane = new GridPane(), Styles.PADDING, Styles.PADDING);

        addPairs(List.of(
                new Pair<>("Název", name),
                new Pair<>("Datum konání", date),
                new Pair<>("Výherce", winner)
        ));
    }

    @Override
    public String getDecoratedString() {
        return repr;
    }

    private void addPairs(List<Pair<String, String>> pairs) {
        for (var pair : pairs) {
            pane.add(new Label(pair.getKey()), 0, gridIncr);
            pane.add(new Label(pair.getValue()), 1, gridIncr);

            gridIncr++;
        }
    }

    @Override
    public Pane getDecoratedWindow() {
        return pane;
    }
}
