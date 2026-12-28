package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.ScheduleAlreadyExistsException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class PostgresScheduleStore implements ScheduleStore {
    private static final String UNIQUE_VIOLATION = "23505";
    private static final String NAME_INDEX = "schedules_name";
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS schedules (id TEXT PRIMARY KEY, json TEXT NOT NULL, "
            + "insertion_order BIGINT GENERATED ALWAYS AS IDENTITY)";
    private static final String CREATED = "ALTER TABLE schedules ADD COLUMN IF NOT EXISTS created TIMESTAMPTZ, ALTER COLUMN created SET DEFAULT now()";
    private static final String NAME = "CREATE UNIQUE INDEX IF NOT EXISTS " + NAME_INDEX + " ON schedules (lower((json::jsonb) ->> 'name'))";
    private static final String INSERT = "INSERT INTO schedules (id, json) VALUES (?, ?)";
    private static final String SELECT = "SELECT id, json FROM schedules";
    private final DataSource dataSource;
    private final JsonScheduleSerializer serializer = new JsonScheduleSerializer();

    public PostgresScheduleStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(CREATED);
            statement.execute(NAME);
        }
    }

    @Override
    public void save(String id, Schedule schedule) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, id);
            statement.setString(2, serializer.serialize(schedule));
            statement.executeUpdate();
        } catch (SQLException e) {
            if (isNameInUse(e)) throw new ScheduleAlreadyExistsException(schedule.name());
            throw new StorageException("Could not save schedule " + id, e);
        }
    }

    private static boolean isNameInUse(SQLException e) {
        return UNIQUE_VIOLATION.equals(e.getSQLState()) && e.getMessage().contains(NAME_INDEX);
    }

    @Override
    public Optional<Schedule> load(String id) {
        return Optional.ofNullable(query(SELECT + " WHERE id = ?", id).get(id));
    }

    @Override
    public Map<String, Schedule> all() {
        return query(SELECT + " ORDER BY insertion_order");
    }

    private Map<String, Schedule> query(String sql, String... parameters) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new StorageException("Could not read schedules", e);
        }
    }

    private Map<String, Schedule> read(ResultSet rows) throws SQLException {
        Map<String, Schedule> schedules = new LinkedHashMap<>();
        while (rows.next()) schedules.put(rows.getString("id"), serializer.deserialize(rows.getString("json")));
        return schedules;
    }
}
