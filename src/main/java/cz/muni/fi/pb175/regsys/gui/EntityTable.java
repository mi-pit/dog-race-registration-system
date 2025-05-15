package cz.muni.fi.pb175.regsys.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.util.Pair;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class EntityTable<T> extends TableView<T> {
    private Consumer<T> doubleClickFunc = null;

    public EntityTable(ObservableList<T> ls,
                       List<Pair<String, Function<T, String>>> columnValueGetter) {
        setItems(ls);

        for (var pair : columnValueGetter) {
            TableColumn<T, String> col = new TableColumn<>(pair.getKey());
            col.setCellValueFactory(e -> new SimpleStringProperty(pair.getValue().apply(e.getValue())));

            getColumns().add(col);
        }

        setRowFactory(tv -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty() && doubleClickFunc != null) {
                    T item = row.getItem();
                    doubleClickFunc.accept(item);
                }
            });
            return row;
        });
    }

    public void setOnDoubleClick(Consumer<T> f) {
        doubleClickFunc = f;
    }
}
