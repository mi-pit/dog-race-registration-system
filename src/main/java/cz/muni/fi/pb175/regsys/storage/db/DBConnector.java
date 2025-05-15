package cz.muni.fi.pb175.regsys.storage.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(SQLiteDatabaseManager.JDBC_URL);
    }
}
