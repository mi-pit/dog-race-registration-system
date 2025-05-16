package cz.muni.fi.pb175.regsys.gui;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.util.Pair;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class EntityTable<T> extends TableView<T> {
    private static final int ICON_SIZE = 15;
    private static final ImageView CROSS_LABEL = new ImageView(
            new Image("/X_icon.png", ICON_SIZE, ICON_SIZE, true, true));

    private Consumer<T> showItemFunction = null;
    private Consumer<T> itemDeleter = null;

    public EntityTable(ObservableList<T> ls,
                       List<Pair<String, Function<T, String>>> columnValueGetter,
                       Function<T, Boolean> canDeleteFunction) {
        setItems(ls);

        for (var pair : columnValueGetter) {
            TableColumn<T, String> col = new TableColumn<>(pair.getKey());
            col.setCellValueFactory(e -> new SimpleStringProperty(pair.getValue().apply(e.getValue())));

            getColumns().add(col);
        }

        setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && showItemFunction != null) {
                showItemFunction.accept(getSelectionModel().getSelectedItem());
            }
        });
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && showItemFunction != null) {
                showItemFunction.accept(getSelectionModel().getSelectedItem());
            }
        });

        MenuItem deleteItemMenuItem = new MenuItem("Smazat");
        deleteItemMenuItem.setOnAction(e -> itemDeleter.accept(getSelectionModel().getSelectedItem()));
        deleteItemMenuItem.setGraphic(CROSS_LABEL); // fixme

        BooleanBinding canDelete = Bindings.createBooleanBinding(
                () -> canDeleteFunction.apply(getSelectionModel().getSelectedItem()),
                getSelectionModel().selectedItemProperty()
        );
        deleteItemMenuItem.disableProperty().bind(canDelete.not());

        setContextMenu(new ContextMenu(deleteItemMenuItem));
    }

    public void setShowItemFunction(Consumer<T> showItemFunction) {
        this.showItemFunction = showItemFunction;
    }

    public void setItemDeleter(Consumer<T> itemDeleter) {
        this.itemDeleter = itemDeleter;
    }
}
