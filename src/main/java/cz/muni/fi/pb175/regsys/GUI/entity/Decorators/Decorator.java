package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class Decorator {
    private final GridPane pane;
    private int gridIncr = 0;

    protected Decorator(Map<String, String> fields) {
        this.pane = new GridPane();
        Styles.setGridPadding(pane, Styles.PADDING, Styles.PADDING);

        addPairs(fields);
    }

    protected Decorator(String[][] fields) {
        this(Stream.of(fields).collect(Collectors.toMap(data -> data[0], data -> data[1])));
    }

    protected void addPairs(Map<String, String> pairs) {
        for (var pair : pairs.entrySet()) {
            pane.add(new Label(pair.getKey()), 0, gridIncr);
            pane.add(new Label(pair.getValue()), 1, gridIncr);

            gridIncr++;
        }
    }

    public Pane getDecoratedWindow() {
        return pane;
    }
}
