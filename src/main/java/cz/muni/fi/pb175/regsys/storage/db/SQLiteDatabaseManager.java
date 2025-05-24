package cz.muni.fi.pb175.regsys.storage.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages an on‑disk SQLite database and its schema.
 */
public class SQLiteDatabaseManager {
    public static final String PRODUCTION_INSTANCE_DB_FILE = "appdata.db";
    private final String jdbcUrl;

    // private: use factory
    private SQLiteDatabaseManager(String file) {
        jdbcUrl = "jdbc:sqlite:" + file;
    }

    /**
     * Factory for production instance.
     *
     * @return a new manager pointing at ./appdata.db
     */
    public static SQLiteDatabaseManager createProductionInstance() {
        return createInstance(PRODUCTION_INSTANCE_DB_FILE);
    }

    /**
     * Factory for production instance.
     *
     * @param dbFile file name
     * @return a new manager pointing at file specified by param
     */
    public static SQLiteDatabaseManager createInstance(String dbFile) {
        return new SQLiteDatabaseManager(dbFile);
    }

    /**
     * Initialize all required tables if missing.
     * <p>
     * Should be idempotent
     */
    public void initSchema() {
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  username TEXT NOT NULL UNIQUE,
                  passwordHash TEXT NOT NULL
                );
                """;

        String createDogs = """
                CREATE TABLE IF NOT EXISTS dogs (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL,
                  owner_id INTEGER NOT NULL REFERENCES users(id),
                  birth_date TEXT,
                  size TEXT,
                  race TEXT
                );
                """;

        String createRaces = """
                CREATE TABLE IF NOT EXISTS races (
                  id         INTEGER PRIMARY KEY AUTOINCREMENT,
                  name       TEXT    NOT NULL,
                  date       TEXT,
                  winner_id  INTEGER REFERENCES dogs(id)
                );
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createDogs);
            stmt.execute(createRaces);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize schema", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }
}
