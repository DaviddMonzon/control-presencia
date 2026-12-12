package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SqliteClockingStore implements ClockingStore {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss");
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS clockings (id TEXT PRIMARY KEY, "
            + "employee TEXT NOT NULL COLLATE NOCASE, time TEXT NOT NULL, type TEXT NOT NULL, origin TEXT NOT NULL, "
            + "created TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)";
    private static final String INDEX = "CREATE INDEX IF NOT EXISTS clockings_by_employee ON clockings (employee, time)";
    private static final String INSERT = "INSERT INTO clockings (id, employee, time, type, origin) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, employee, time, type, origin FROM clockings";
    private final Connection connection;

    public SqliteClockingStore(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(INDEX);
        }
    }

    @Override
    public synchronized void save(String id, Clocking clocking) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, id);
            statement.setString(2, clocking.employee());
            statement.setString(3, clocking.time().format(TIME));
            statement.setString(4, clocking.type().name());
            statement.setString(5, clocking.origin().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save clocking " + id, e);
        }
    }

    @Override
    public synchronized Optional<Clocking> load(String id) {
        return Optional.ofNullable(query(SELECT + " WHERE id = ?", id).get(id));
    }

    @Override
    public synchronized Map<String, Clocking> all() {
        return query(SELECT + " ORDER BY rowid");
    }

    @Override
    public synchronized Optional<Clocking> lastOf(String employee) {
        return query(SELECT + " WHERE employee = ? ORDER BY time DESC, rowid DESC LIMIT 1", employee).values().stream().findFirst();
    }

    @Override
    public synchronized Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to) {
        return query(SELECT + " WHERE employee = ? AND time >= ? AND time < ? ORDER BY time, rowid",
                employee, from.format(TIME), to.format(TIME));
    }

    private Map<String, Clocking> query(String sql, String... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read clockings", e);
        }
    }

    private static Map<String, Clocking> read(ResultSet rows) throws SQLException {
        Map<String, Clocking> clockings = new LinkedHashMap<>();
        while (rows.next()) clockings.put(rows.getString("id"), new Clocking(rows.getString("employee"),
                LocalDateTime.parse(rows.getString("time")), ClockingType.valueOf(rows.getString("type")),
                ClockingOrigin.valueOf(rows.getString("origin"))));
        return clockings;
    }
}
