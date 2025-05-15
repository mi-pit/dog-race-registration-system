package cz.muni.fi.pb175.regsys.gui;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

import java.util.Arrays;

import static cz.muni.fi.pb175.regsys.gui.Styles.StyleGround.BACK;
import static cz.muni.fi.pb175.regsys.gui.Styles.StyleGround.FORE;

/**
 * An abstract class with constants to ensure visual unity in a JavaFX app
 */
public final class Styles {
    public static final int PADDING = 10;
    public static final Color DEF_BACKGROUND_COLOR = Color.rgb(0xC0, 0xD0, 0xD0);
    public static final Color DEF_HEADER_COLOR = Color.THISTLE;

    public static final Color DEF_BORDER_COLOR = Color.grayRgb(0x20);

    public static final Color REMOVE_BUTTON_COLOR = Color.rgb(0xD0, 0x50, 0x50);

    public static final Border INSIDE_BORDER = getBorder(DEF_BORDER_COLOR, 0);
    public static final Border OUTSIDE_BORDER = getBorder(DEF_BORDER_COLOR, 0, new BorderWidths(2));

    public static final int IMAGE_SIZE = 30;

    /**
     * Prevent instantiation
     */
    private Styles() {
    }

    public static String getTextFieldString(TextField t) {
        return t.getText().strip();
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the color.<br>
     *
     * @param rgbStr A String with the Hex representation of the desired color.<br>
     *               Must be 3, 6 or 8 hex characters long
     * @return A string with the style to set the color
     */
    public static String getColorStyle(StyleGround ground, String rgbStr) {
        if (Arrays.stream(new int[]{3, 6, 8}) // the string must be a certain length
                .noneMatch(e -> e == rgbStr.length())) {
            System.err.println("getBackgroundColorStyle: invalid rgbStr value");
            throw new IllegalArgumentException("Invalid format");
        }
        return "-fx-" + ground.name().toLowerCase() + "ground-color: #" + rgbStr + ";";
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the background color.<br>
     *
     * @param r  amount of red from 0 to 0xff (255)
     * @param g  amount of green from 0 to 0xff (255)
     * @param b  amount of blue from 0 to 0xff (255)
     * @param op opacity
     * @return A string with the style to set the background color
     */
    public static String getColorStyle(StyleGround ground, int r, int g, int b, int op) {
        String rgbStr = String.format("%02X%02X%02X%02X", r, g, b, op);
        // the "%02X" formats the number as two hexadecimal digits
        return getColorStyle(ground, rgbStr);
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the background color.<br>
     *
     * @param r amount of red from 0 to 0xff (255)
     * @param g amount of green from 0 to 0xff (255)
     * @param b amount of blue from 0 to 0xff (255)
     * @return A string with the style to set the background color
     */
    public static String getColorStyle(StyleGround ground, int r, int g, int b) {
        return getColorStyle(ground, r, g, b, 0xff); // full opacity
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the background color.<br>
     *
     * @param rgb A Color
     * @return A string with the style to set the background color
     */
    public static String getColorStyle(StyleGround ground, Color rgb) {
        return getColorStyle(ground,
                (int) (rgb.getRed() * 0xff),
                (int) (rgb.getGreen() * 0xff),
                (int) (rgb.getBlue() * 0xff),
                (int) (rgb.getOpacity() * 0xff)
        );
    }

    /**
     * Offsets a color by ‹ r, g, b › amount. If the total value for a color
     * would be greater than 0xff, sets that channel to exactly 0xff
     *
     * @param rgb Color to be offset
     * @param r   amount of red from 0 to 0xff (255)
     * @param g   amount of green from 0 to 0xff (255)
     * @param b   amount of blue from 0 to 0xff (255)
     * @return A new Color object with the new values
     */
    public static Color offsetColor(Color rgb, int r, int g, int b) {
        r = Math.min((int) (rgb.getRed() * 0xff) + r, 0xff);
        g = Math.min((int) (rgb.getGreen() * 0xff) + g, 0xff);
        b = Math.min((int) (rgb.getBlue() * 0xff) + b, 0xff);

        return Color.rgb(r, g, b);
    }

    /**
     * Offsets a color by ‹ off › amount. If the total value for a color
     * would be greater than 0xff, sets that channel to exactly 0xff
     *
     * @param rgb Color to be offset
     * @param off amount of red, green and blue to offset by (from 0 to 0xff)
     * @return A new Color object with the new values
     */
    public static Color offsetColor(Color rgb, int off) {
        return offsetColor(rgb, off, off, off);
    }

    /**
     * Sets a {@link GridPane}'s padding both in and out
     *
     * @param grid   GridPane to be padded
     * @param padIn  Inner padding
     * @param padOut Outer padding
     */
    public static void setGridPadding(GridPane grid, int padIn, int padOut) {
        grid.setVgap(padIn);
        grid.setHgap(padIn);
        grid.setPadding(new Insets(padOut));
    }

    /**
     * Creates a new Border object with a set color and corner radius<br>
     * Default width
     *
     * @param rgb    Color of the new border
     * @param radius Corner radius for the border
     * @return A new Border object
     */
    public static Border getBorder(Color rgb, double radius) {
        return getBorder(rgb, radius, BorderWidths.DEFAULT);
    }

    /**
     * Creates a new Border object with a set color, corner radius and width
     *
     * @param rgb    Color of the new border
     * @param radius Corner radius for the border
     * @param widths Width of the border wall
     * @return A new Border object
     */
    public static Border getBorder(Color rgb, double radius, BorderWidths widths) {
        return new Border(new BorderStroke(
                rgb,
                BorderStrokeStyle.SOLID,
                new CornerRadii(radius),
                widths));
    }

    public static Button getHeaderButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                Styles.getColorStyle(BACK, 0, 0, 0, 0)
                        + Styles.getColorStyle(FORE, Styles.DEF_HEADER_COLOR.invert())
        );
        button.setCursor(Cursor.HAND);
        button.setBorder(INSIDE_BORDER);
        return button;
    }

    public enum StyleGround {FORE, BACK}
}
