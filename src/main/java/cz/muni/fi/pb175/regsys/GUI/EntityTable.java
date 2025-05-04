package cz.muni.fi.pb175.regsys.GUI;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Pair;

import java.util.List;
import java.util.function.Function;

public class EntityTable<T> extends TableView<T> {
    public EntityTable(ObservableList<T> ls,
                       List<Pair<String, Function<T, String>>> list) {
        setItems(ls);
        setColumnResizePolicy(e -> false);

        for (var pair : list) {
            TableColumn<T, String> col = new TableColumn<>(pair.getKey());
            col.setCellValueFactory(e -> new SimpleStringProperty(pair.getValue().apply(e.getValue())));

            getColumns().add(col);
        }
    }
}
