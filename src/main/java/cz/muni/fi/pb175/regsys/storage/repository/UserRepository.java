package cz.muni.fi.pb175.regsys.storage.repository;

import cz.muni.fi.pb175.regsys.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository extends JdbcRepository<User> {
    /**
     * Constructs a UserRepository using the default production database.
     */
    public UserRepository() {
    }

    /**
     * Constructs a UserRepository using a specified database file.
     *
     * @param dbFile the path to the SQLite database file
     */
    public UserRepository(String dbFile) {
        super(dbFile);
    }

    @Override
    protected String tableName() {
        return "users";
    }

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("passwordHash")
        );
    }

    @Override
    protected String insertSql() {
        return "INSERT INTO users(username,passwordHash) VALUES(?,?)";
    }

    @Override
    protected void fillInsert(PreparedStatement ps, User u) throws SQLException {
        ps.setString(1, u.name());
        ps.setString(2, u.passwordHash());
    }

    /**
     * Finds a user by their username.
     *
     * @param username the username to search for
     * @return the User if found, otherwise null
     */
    public User findByName(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Finds a user by their ID.
     *
     * @param id the ID of the user
     * @return the User if found, otherwise null
     */
    public User findById(long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Updates an existing user's information in the database.
     *
     * @param oldUser the user to update
     * @param newUser the updated user data
     * @throws IllegalStateException if the number of updated rows is not exactly one
     */
    public void updateUser(User oldUser, User newUser) {
        String sql = """
                UPDATE users
                   SET username = ?,
                       passwordHash = ?
                 WHERE id = ?
                """;

        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, newUser.name());
            ps.setString(2, newUser.passwordHash());
            ps.setLong(3, oldUser.id());

            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new IllegalStateException(
                        "Expected to update 1 row for user id=" + oldUser.id() + " but updated " + updated);
            }
            System.out.printf("Updated \"%s\" -> %s%n", oldUser.name(), newUser.name());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
