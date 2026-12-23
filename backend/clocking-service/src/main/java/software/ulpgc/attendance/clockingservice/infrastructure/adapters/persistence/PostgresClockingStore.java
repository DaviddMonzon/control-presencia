package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.*;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.usecases.IncoherentClockingException;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;

public class PostgresClockingStore implements ClockingStore {
    private static final String UNIQUE_VIOLATION = "23505";
    private static final String CHAIN_INDEX = "clockings_chain";
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS clockings (id TEXT PRIMARY KEY, employee TEXT NOT NULL, "
            + "time TIMESTAMP NOT NULL, type TEXT NOT NULL, origin TEXT NOT NULL, previous TEXT NOT NULL, seal TEXT NOT NULL, "
            + "insertion_order BIGINT GENERATED ALWAYS AS IDENTITY)";
    private static final String CREATED = "ALTER TABLE clockings ADD COLUMN IF NOT EXISTS created TIMESTAMPTZ, ALTER COLUMN created SET DEFAULT now()";
    private static final String INDEX = "CREATE INDEX IF NOT EXISTS clockings_by_employee ON clockings (lower(employee), time)";
    private static final String CHAIN = "CREATE UNIQUE INDEX IF NOT EXISTS " + CHAIN_INDEX + " ON clockings (lower(employee), previous)";
    private static final String INSERT = "INSERT INTO clockings (id, employee, time, type, origin, previous, seal) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, employee, time, type, origin, previous, seal FROM clockings";
    private static final String OF_EMPLOYEE = SELECT + " WHERE lower(employee) = lower(?)";
    private final DataSource dataSource;

    public PostgresClockingStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(CREATED);
            statement.execute(INDEX);
            statement.execute(CHAIN);
        }
    }

    @Override
    public void save(SealedClocking sealed) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, sealed.id());
            statement.setString(2, sealed.clocking().employee());
            statement.setObject(3, sealed.clocking().time());
            statement.setString(4, sealed.clocking().type().name());
            statement.setString(5, sealed.clocking().origin().name());
            statement.setString(6, sealed.previous().hash());
            statement.setString(7, sealed.seal().hash());
            statement.executeUpdate();
        } catch (SQLException e) {
            if (isForkOfTheChain(e)) throw new IncoherentClockingException(sealed.clocking());
            throw new StorageException("Could not save clocking " + sealed.id(), e);
        }
    }

    private static boolean isForkOfTheChain(SQLException e) {
        return UNIQUE_VIOLATION.equals(e.getSQLState()) && e.getMessage().contains(CHAIN_INDEX);
    }

    @Override
    public Optional<Clocking> load(String id) {
        return Optional.ofNullable(byId(query(SELECT + " WHERE id = ?", id)).get(id));
    }

    @Override
    public Map<String, Clocking> all() {
        return byId(query(SELECT + " ORDER BY insertion_order"));
    }

    @Override
    public Optional<SealedClocking> lastOf(String employee) {
        return query(OF_EMPLOYEE + " ORDER BY insertion_order DESC LIMIT 1", employee).stream().findFirst();
    }

    @Override
    public Optional<Clocking> previousOf(String employee, LocalDateTime time) {
        return query(OF_EMPLOYEE + " AND time <= ? ORDER BY time DESC, insertion_order DESC LIMIT 1", employee, time).stream()
                .findFirst().map(SealedClocking::clocking);
    }

    @Override
    public Optional<Clocking> nextOf(String employee, LocalDateTime time) {
        return query(OF_EMPLOYEE + " AND time > ? ORDER BY time, insertion_order LIMIT 1", employee, time).stream()
                .findFirst().map(SealedClocking::clocking);
    }

    @Override
    public Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to) {
        return byId(sealedOf(employee, from, to));
    }

    @Override
    public List<SealedClocking> sealedOf(String employee, LocalDateTime from, LocalDateTime to) {
        return query(OF_EMPLOYEE + " AND time >= ? AND time < ? ORDER BY time, insertion_order", employee, from, to);
    }

    @Override
    public ClockingChain chainOf(String employee) {
        return new ClockingChain(query(OF_EMPLOYEE + " ORDER BY insertion_order", employee));
    }

    private static Map<String, Clocking> byId(List<SealedClocking> clockings) {
        return clockings.stream().collect(toMap(SealedClocking::id, SealedClocking::clocking, (first, second) -> first, LinkedHashMap::new));
    }

    private List<SealedClocking> query(String sql, Object... parameters) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new StorageException("Could not read clockings", e);
        }
    }

    private static List<SealedClocking> read(ResultSet rows) throws SQLException {
        List<SealedClocking> clockings = new ArrayList<>();
        while (rows.next()) clockings.add(new SealedClocking(rows.getString("id"), clockingOf(rows),
                new Seal(rows.getString("previous")), new Seal(rows.getString("seal"))));
        return clockings;
    }

    private static Clocking clockingOf(ResultSet row) throws SQLException {
        return new Clocking(row.getString("employee"), row.getObject("time", LocalDateTime.class),
                ClockingType.valueOf(row.getString("type")), ClockingOrigin.valueOf(row.getString("origin")));
    }
}
