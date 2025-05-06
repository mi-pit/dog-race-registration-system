package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.gui.Styles;
import javafx.geometry.HPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class Decorator {
    private final GridPane pane;
    private int gridIncr = 0;

    protected Decorator(Map<String, String> fields) {
        this.pane = new GridPane();
        Styles.setGridPadding(pane, Styles.PADDING, Styles.PADDING);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.RIGHT);     // Align labels to the right
        col1.setMinWidth(100);              // Or use setPrefWidth()

        pane.getColumnConstraints().add(col1);

        addPairs(fields);
    }

    protected Decorator(String[][] fields) {
        this(Stream.of(fields).collect(Collectors.toMap(data -> data[0], data -> data[1])));
    }

    private void addPairs(Map<String, String> pairs) {
        for (var pair : pairs.entrySet()) {
            Label keyLabel = new Label(pair.getKey() + ":");
            keyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

            Label valueLabel = new Label(pair.getValue());
            valueLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));

            pane.add(keyLabel, 0, gridIncr);
            pane.add(valueLabel, 1, gridIncr);

            gridIncr++;
        }
    }

    public Pane getDecoratedWindow() {
        return pane;
    }
}
