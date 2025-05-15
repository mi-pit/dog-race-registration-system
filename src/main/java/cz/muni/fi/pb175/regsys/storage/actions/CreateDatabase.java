package cz.muni.fi.pb175.regsys.storage.actions;

import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;

/**
 * Stand‑alone program to create (and initialize) the SQLite database.
 */
public final class CreateDatabase {

    /**
     * Create a SQLite database. DB will appear as `appdata.db` in your working directory,
     * with `users` and `dogs` tables defined.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        var dbManager = SQLiteDatabaseManager.createProductionInstance();
        dbManager.initSchema();
        System.out.println("Database created...");
    }
}
