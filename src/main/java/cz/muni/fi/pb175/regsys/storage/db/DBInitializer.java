package cz.muni.fi.pb175.regsys.storage.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DBInitializer {
    public static void init() {
        String createDogs = """
                CREATE TABLE IF NOT EXISTS dogs (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL,
                  owner TEXT NOT NULL,
                  birth_date TEXT,
                  size TEXT,
                  race TEXT
                );
                """;

        try (Connection conn = DBConnector.connect();
             var stmt = conn.createStatement()) {
            stmt.execute(createDogs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
