package cz.muni.fi.pb175.regsys.Util;

import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.TextInputControl;

public abstract class ControlUtils {
    public static void reset(TextInputControl ctrl) {
        ctrl.setText("");
    }

    public static void reset(ComboBoxBase<?> ctrl) {
        ctrl.setValue(null);
    }

    public static void reset(Control ctrl) {
        if (ctrl instanceof TextInputControl tic)
            reset(tic);
        else if (ctrl instanceof ComboBoxBase<?> cbb)
            reset(cbb);
    }
}
