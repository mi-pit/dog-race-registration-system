package cz.muni.fi.pb175.regsys.storage.repository;

import cz.muni.fi.pb175.regsys.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository extends JdbcRepository<User> {
    public UserRepository() {
    }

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
