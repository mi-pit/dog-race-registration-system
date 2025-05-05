package cz.muni.fi.pb175.regsys.GUI.entity.Decorators;

import cz.muni.fi.pb175.regsys.GUI.Styles;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.util.Pair;

import java.util.List;

public abstract class Decorator {
    protected final String repr;
    protected final GridPane pane;
    private int gridIncr = 0;

    protected Decorator(String repr) {
        this.repr = repr;
        this.pane = new GridPane();
        Styles.setGridPadding(pane, Styles.PADDING, Styles.PADDING);
    }

    protected void addPairs(List<Pair<String, String>> pairs) {
        for (var pair : pairs) {
            pane.add(new Label(pair.getKey()), 0, gridIncr);
            pane.add(new Label(pair.getValue()), 1, gridIncr);

            gridIncr++;
        }
    }

    public String getDecoratedString() {
        return repr;
    }

    public Pane getDecoratedWindow() {
        return pane;
    }
}
