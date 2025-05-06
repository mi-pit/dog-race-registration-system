package cz.muni.fi.pb175.regsys.util;

import java.io.PrintWriter;
import java.io.StringWriter;

public final class StringUtil {
    public static final String NULL_OBJECT_STRING = "null";

    public static String toStringNullable(Object object) {
        return toStringNullable(object, NULL_OBJECT_STRING);
    }

    public static String toStringNullable(Object object, String def) {
        if (object == null)
            return def;

        return object.toString();
    }

    public static String getExceptionStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}
