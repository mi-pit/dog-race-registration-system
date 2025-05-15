module cz.muni.fi.pb175.regsys {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cz.muni.fi.pb175.regsys to javafx.fxml;
    exports cz.muni.fi.pb175.regsys;
}
