package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.sql.*;
import java.util.*;

public class SqliteScheduleStore implements ScheduleStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS schedules (id TEXT PRIMARY KEY, json TEXT NOT NULL, created TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)";
    private final Connection connection;
    private final JsonScheduleSerializer serializer = new JsonScheduleSerializer();

    public SqliteScheduleStore(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
        }
    }

    @Override
    public synchronized void save(String id, Schedule schedule) {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO schedules (id, json) VALUES (?, ?)")) {
            statement.setString(1, id);
            statement.setString(2, serializer.serialize(schedule));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public synchronized Optional<Schedule> load(String id) {
        return Optional.ofNullable(query("SELECT id, json FROM schedules WHERE id = ?", id).get(id));
    }

    @Override
    public synchronized Map<String, Schedule> all() {
        return query("SELECT id, json FROM schedules ORDER BY created, rowid");
    }

    private Map<String, Schedule> query(String sql, String... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Schedule> read(ResultSet rows) throws SQLException {
        Map<String, Schedule> schedules = new LinkedHashMap<>();
        while (rows.next()) schedules.put(rows.getString("id"), serializer.deserialize(rows.getString("json")));
        return schedules;
    }
}
