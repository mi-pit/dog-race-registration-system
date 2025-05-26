package cz.muni.fi.pb175.regsys.storage.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages an on‑disk SQLite database and its schema.
 */
public final class SQLiteDatabaseManager {
    public static final String PRODUCTION_INSTANCE_DB_FILE = "appdata.db";
    private final String jdbcUrl;

    // private: use factory
    private SQLiteDatabaseManager(String file) {
        jdbcUrl = "jdbc:sqlite:" + file;
    }

    /**
     * Factory method that creates a database manager for the production database.
     *
     * @return a new {@link SQLiteDatabaseManager} instance pointing to {@code ./appdata.db}
     */
    public static SQLiteDatabaseManager createProductionInstance() {
        return createInstance(PRODUCTION_INSTANCE_DB_FILE);
    }

    /**
     * Factory method that creates a database manager for a specified SQLite database file.
     *
     * @param dbFile the name of the database file
     * @return a new {@link SQLiteDatabaseManager} instance pointing to the specified file
     */
    public static SQLiteDatabaseManager createInstance(String dbFile) {
        return new SQLiteDatabaseManager(dbFile);
    }

    /**
     * Initialize all required tables if missing.
     * <p>
     * It sets up the {@code users}, {@code dogs}, and {@code races} tables.
     * </p>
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

        String createDogRaceRel = """
                CREATE TABLE IF NOT EXISTS races (
                  id         INTEGER PRIMARY KEY AUTOINCREMENT,
                  dog_id     INTEGER NOT NULL REFERENCES dogs,
                  race_id    INTEGER NOT NULL REFERENCES races
                );
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createDogs);
            stmt.execute(createRaces);
            stmt.execute(createDogRaceRel);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize schema", e);
        }
    }

    /**
     * Provides a new JDBC connection to the SQLite database.
     *
     * @return a {@code Connection} object to the database
     * @throws SQLException if a connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }
}
