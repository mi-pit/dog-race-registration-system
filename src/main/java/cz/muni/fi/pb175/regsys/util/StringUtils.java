package cz.muni.fi.pb175.regsys.util;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Utility class providing helper methods for working with {@link String} and object representations.
 *
 * <p>This class is final and cannot be instantiated or extended.</p>
 */
public final class StringUtils {
    public static final String NULL_OBJECT_STRING = "null";

    /**
     * Converts an object to a string, returning {@link #NULL_OBJECT_STRING} if the object is {@code null}.
     *
     * @param object the object to convert
     * @return the object's string representation or "null" if the object is {@code null}
     */
    public static String toStringNullable(Object object) {
        return toStringNullable(object, NULL_OBJECT_STRING);
    }

    /**
     * Converts an object to a string, returning a specified default value if the object is {@code null}.
     *
     * @param object the object to convert
     * @param def    the default string to return if the object is {@code null}
     * @return the object's string representation or {@code def} if the object is {@code null}
     */
    public static String toStringNullable(Object object, String def) {
        if (object == null) {
            return def;
        }

        return object.toString();
    }

    /**
     * Turns a dog into a properly formatted string
     *
     * @param dog dog
     * @return Dog's name with owner's name in parentheses
     */
    public static String getDogNameWithOwner(Dog dog) {
        return dog.name() + " (" + dog.owner().name() + ")";
    }

    /**
     * @param race race
     * @return "Zatím nikdo" || winner's name + winner's owner's name
     */
    public static String getRaceWinnerString(Race race) {
        if (race.winner() == null) {
            return "Zatím nikdo";
        }

        return getDogNameWithOwner(race.winner());
    }

    /**
     * Converts an {@link Exception}'s stack trace to a string.
     *
     * @param e the exception to convert
     * @return a string representation of the exception's stack trace
     */
    public static String getExceptionStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}
