package cz.muni.fi.pb175.regsys.storage.repository;

import cz.muni.fi.pb175.regsys.model.Dog;
import cz.muni.fi.pb175.regsys.model.Race;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RaceRepository extends JdbcRepository<Race> {
    private final DogRepository dogRepo = new DogRepository();

    /**
     * Constructs a RaceRepository using the default production database.
     */
    public RaceRepository() {
    }

    /**
     * Constructs a RaceRepository using a specified database file.
     *
     * @param dbFile the path to the SQLite database file
     */
    public RaceRepository(String dbFile) {
        super(dbFile);
    }

    @Override
    protected String tableName() {
        return "races";
    }

    @Override
    protected Race mapRow(ResultSet rs) throws SQLException {
        // TODO: race::dogs

        long id = rs.getLong("id");
        String name = rs.getString("name");
        String dateStr = rs.getString("date");
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : null;

        long winnerId = rs.getLong("winner_id");
        Dog winner = rs.wasNull()
                ? null
                : dogRepo.findById(winnerId);

        return new Race(id, name, date, winner);
    }

    @Override
    protected String insertSql() {
        return """
                INSERT INTO races(name, date, winner_id)
                VALUES (?, ?, ?)
                """;
    }

    @Override
    protected void fillInsert(PreparedStatement ps, Race race) throws SQLException {
        ps.setString(1, race.name());
        // date may be null
        if (race.date() != null) {
            ps.setString(2, race.date().toString());
        } else {
            ps.setNull(2, Types.VARCHAR);
        }
        // winner may be null
        if (race.winner() != null) {
            Optional<Dog> winner = dogRepo.findAll().stream().filter(race.winner()::equals).findFirst();
            assert winner.isPresent();
            ps.setLong(3, winner.get().id());
        } else {
            ps.setNull(3, Types.INTEGER);
        }
    }

    /**
     * Finds a race in the database that equals the given race.
     *
     * @param race the Race object to search for
     * @return an Optional containing the matching Race if found, or empty otherwise
     */
    public Optional<Race> find(Race race) {
        List<Race> races = super.findAll();
        return races.stream().filter(race::equals).findAny();
    }

    /**
     * Deletes the given race from the database if it is present.
     *
     * @param race the Race to delete
     */
    public void deleteIfPresent(Race race) {
        Optional<Race> maybeRace = find(race);
        maybeRace.ifPresent(rejs -> deleteById(rejs.id()));
    }
}
