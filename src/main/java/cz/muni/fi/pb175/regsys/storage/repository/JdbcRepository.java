package cz.muni.fi.pb175.regsys.storage.repository;

import cz.muni.fi.pb175.regsys.storage.db.SQLiteDatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public abstract class JdbcRepository<T> {
    protected final SQLiteDatabaseManager dbManager;

    /**
     * Creates a new repository instance using the default production database.
     */
    public JdbcRepository() {
        dbManager = SQLiteDatabaseManager.createProductionInstance();
    }

    /**
     * Creates a new repository instance using a custom database file.
     *
     * @param dbFile the path to the SQLite database file
     */
    public JdbcRepository(String dbFile) {
        dbManager = SQLiteDatabaseManager.createInstance(dbFile);
    }

    /**
     * Return the table name, e.g. "users" or "dogs"
     */
    protected abstract String tableName();

    /**
     * Map a JDBC ResultSet row to your entity T
     */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /**
     * Fill the INSERT statement’s parameters from an entity
     */
    protected abstract void fillInsert(PreparedStatement ps, T entity) throws SQLException;

    /**
     * SQL for inserting a new row
     */
    protected abstract String insertSql();

    /**
     * Inserts the given entity into the database.
     *
     * @param entity the entity to add
     * @throws RuntimeException if a database access error occurs
     */
    public void add(T entity) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql())) {
            fillInsert(ps, entity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves all entities from the corresponding database table.
     *
     * @return a list of all entities stored in the database
     * @throws RuntimeException if a database access error occurs
     */
    public List<T> findAll() {
        String sql = "SELECT * FROM " + tableName();
        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            var list = new java.util.ArrayList<T>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Deletes an entity from the database by its ID.
     *
     * @param id the primary key of the entity to delete
     * @throws RuntimeException if a database access error occurs
     */
    public void deleteById(long id) {
        String sql = "DELETE FROM " + tableName() + " WHERE id = ?";
        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
