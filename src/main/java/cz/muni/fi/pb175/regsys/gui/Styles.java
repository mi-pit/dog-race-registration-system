package cz.muni.fi.pb175.regsys.gui;

import cz.muni.fi.pb175.regsys.Main;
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

import java.util.Objects;
import java.util.Set;

/**
 * An abstract class with constants to ensure visual unity in a JavaFX app
 */
public final class Styles {
    public static final String STYLESHEET = Objects.requireNonNull(
            Main.class.getResource("/dark-style.css")).toExternalForm();

    public static final int PADDING = 10;
    public static final Color DEF_HEADER_COLOR = Color.rgb(0x20, 0x30, 0x60);

    public static final Color DEF_BORDER_COLOR = Color.grayRgb(0xFF - 0x20);

    public static final Color REMOVE_BUTTON_COLOR = Color.rgb(0xD0, 0x50, 0x50);

    public static final Border INSIDE_BORDER = getBorder(DEF_BORDER_COLOR, 0, new BorderWidths(2));
    public static final Border OUTSIDE_BORDER = getBorder(Color.BLACK, 0, new BorderWidths(2));

    public static final int IMAGE_SIZE = 30;

    private Styles() {
        /* Prevent instantiation */
    }

    /**
     * Returns the trimmed text content of the given {@link TextField}.
     *
     * @param t the TextField to extract text from
     * @return the text content of the TextField with leading and trailing whitespace removed
     */
    public static String getTextFieldString(TextField t) {
        return t.getText().strip();
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the color.
     *
     * @param ground see {@link StyleGround}
     * @param rgbStr A String with the Hex representation of the desired color.<br>
     *               Must be 3, 6 or 8 hex characters long
     * @return A string with the style to set the color
     */
    public static String getColorStyle(StyleGround ground, String rgbStr) {
        // the string must be a certain length
        if (!Set.of(3, 6, 8).contains(rgbStr.length())) {
            throw new IllegalArgumentException("Invalid format: '" + rgbStr + "'");
        }
        return "-fx-" + ground.name().toLowerCase() + "ground-color: #" + rgbStr + ";";
    }

    /**
     * Creates a css style string to feed to the {@link Node#setStyle(String)}
     * functions to change the background color.
     *
     * @param ground see {@link StyleGround}
     * @param r      amount of red from 0 to 0xff (255)
     * @param g      amount of green from 0 to 0xff (255)
     * @param b      amount of blue from 0 to 0xff (255)
     * @param op     opacity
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
     * @param ground see {@link StyleGround}
     * @param rgb    A Color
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
     * @return {@link GridPane} with padding set to {@code PADDING}
     */
    public static GridPane getPaddedGridPane() {
        GridPane grid = new GridPane();
        setGridPadding(grid, PADDING, PADDING);
        return grid;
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

    /**
     * Creates a styled {@link Button} for the app's header with the specified text.
     * <p>
     * The button has a transparent background, inverted default header text color,
     * hand cursor on hover, and a predefined border style.
     * </p>
     *
     * @param text the text to display on the button
     * @return a {@link Button} instance styled as a header button
     */
    public static Button getHeaderButton(String text) {
        Button button = new Button(text);

        button.setStyle(Styles.getColorStyle(StyleGround.BACK, Color.TRANSPARENT));
        button.setTextFill(DEF_HEADER_COLOR.invert());

        button.setCursor(Cursor.HAND);
        button.setBorder(INSIDE_BORDER);
        return button;
    }

    /**
     * Enum representing the style ground types used for styling elements.
     * <ul>
     *   <li>{@code FORE} - refers to the foreground (e.g., text or icon color).</li>
     *   <li>{@code BACK} - refers to the background (e.g., background color or fill).</li>
     * </ul>
     */
    public enum StyleGround {FORE, BACK}
}
