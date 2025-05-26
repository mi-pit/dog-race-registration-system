package cz.muni.fi.pb175.regsys.storage.repository;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.DogSize;
import cz.muni.fi.pb175.regsys.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class DogRepository extends JdbcRepository<Dog> {
    private final UserRepository users = new UserRepository();

    /**
     * Constructs a DogRepository using the default production database.
     */
    public DogRepository() {
    }

    /**
     * Constructs a DogRepository using a specified database file.
     *
     * @param dbFile the path to the SQLite database file
     */
    public DogRepository(String dbFile) {
        super(dbFile);
    }

    @Override
    protected String tableName() {
        return "dogs";
    }

    @Override
    protected Dog mapRow(ResultSet rs) throws SQLException {
        long ownerId = rs.getLong("owner_id");
        User owner = users.findById(ownerId);

        return new Dog(
                rs.getLong("id"),
                rs.getString("name"),
                owner,
                LocalDate.parse(rs.getString("birth_date")),
                DogSize.valueOf(rs.getString("size")),
                rs.getString("race")
        );
    }

    @Override
    protected String insertSql() {
        return "INSERT INTO dogs(name,owner_id,birth_date,size,race) VALUES(?,?,?,?,?)";
    }

    @Override
    protected void fillInsert(PreparedStatement ps, Dog d) throws SQLException {
        ps.setString(1, d.name());
        ps.setLong(2, d.owner().id());
        ps.setString(3, d.birthDate().toString());
        ps.setString(4, d.size().name());
        ps.setString(5, d.race());
    }

    /**
     * Finds a dog in the database by its ID.
     *
     * @param id the ID of the dog to find
     * @return the Dog entity if found, or null if not found
     * @throws RuntimeException if a database access error occurs
     */
    public Dog findById(long id) {
        String sql = "SELECT * FROM dogs WHERE id = ?";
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
     * Deletes a dog from the database by its name.
     *
     * @param name the name of the dog to delete
     * @throws RuntimeException if a database access error occurs
     */
    public void deleteByName(String name) {
        String sql = "DELETE FROM dogs WHERE name = ?";
        try (var conn = dbManager.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
