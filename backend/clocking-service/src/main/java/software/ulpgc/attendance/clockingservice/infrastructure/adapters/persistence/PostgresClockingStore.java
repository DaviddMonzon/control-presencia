package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class PostgresClockingStore implements ClockingStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS clockings (id TEXT PRIMARY KEY, employee TEXT NOT NULL, "
            + "time TIMESTAMP NOT NULL, type TEXT NOT NULL, origin TEXT NOT NULL, "
            + "insertion_order BIGINT GENERATED ALWAYS AS IDENTITY)";
    private static final String INDEX = "CREATE INDEX IF NOT EXISTS clockings_by_employee ON clockings (lower(employee), time)";
    private static final String INSERT = "INSERT INTO clockings (id, employee, time, type, origin) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, employee, time, type, origin FROM clockings";
    private final DataSource dataSource;

    public PostgresClockingStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(INDEX);
        }
    }

    @Override
    public void save(String id, Clocking clocking) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, id);
            statement.setString(2, clocking.employee());
            statement.setObject(3, clocking.time());
            statement.setString(4, clocking.type().name());
            statement.setString(5, clocking.origin().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save clocking " + id, e);
        }
    }

    @Override
    public Optional<Clocking> load(String id) {
        return Optional.ofNullable(query(SELECT + " WHERE id = ?", id).get(id));
    }

    @Override
    public Map<String, Clocking> all() {
        return query(SELECT + " ORDER BY insertion_order");
    }

    @Override
    public Optional<Clocking> lastOf(String employee) {
        return query(SELECT + " WHERE lower(employee) = lower(?) ORDER BY time DESC, insertion_order DESC LIMIT 1", employee)
                .values().stream().findFirst();
    }

    @Override
    public Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to) {
        return query(SELECT + " WHERE lower(employee) = lower(?) AND time >= ? AND time < ? ORDER BY time, insertion_order",
                employee, from, to);
    }

    private Map<String, Clocking> query(String sql, Object... parameters) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read clockings", e);
        }
    }

    private static Map<String, Clocking> read(ResultSet rows) throws SQLException {
        Map<String, Clocking> clockings = new LinkedHashMap<>();
        while (rows.next()) clockings.put(rows.getString("id"), new Clocking(rows.getString("employee"),
                rows.getObject("time", LocalDateTime.class), ClockingType.valueOf(rows.getString("type")),
                ClockingOrigin.valueOf(rows.getString("origin"))));
        return clockings;
    }
}
