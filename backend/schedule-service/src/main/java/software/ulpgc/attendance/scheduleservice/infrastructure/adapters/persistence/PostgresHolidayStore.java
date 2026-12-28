package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.ports.HolidayStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.HolidayAlreadyExistsException;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PostgresHolidayStore implements HolidayStore {
    private static final String UNIQUE_VIOLATION = "23505";
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS holidays (schedule_id TEXT NOT NULL, date DATE NOT NULL, "
            + "name TEXT NOT NULL, created TIMESTAMPTZ DEFAULT now(), PRIMARY KEY (schedule_id, date))";
    private static final String INSERT = "INSERT INTO holidays (schedule_id, date, name) VALUES (?, ?, ?)";
    private static final String SELECT = "SELECT date, name FROM holidays WHERE schedule_id = ? ORDER BY date";
    private final DataSource dataSource;

    public PostgresHolidayStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
        }
    }

    @Override
    public void save(String schedule, Holiday holiday) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, schedule);
            statement.setObject(2, holiday.date());
            statement.setString(3, holiday.name());
            statement.executeUpdate();
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) throw new HolidayAlreadyExistsException(holiday.date());
            throw new StorageException("Could not save holiday " + holiday.date(), e);
        }
    }

    @Override
    public List<Holiday> of(String schedule) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT)) {
            statement.setString(1, schedule);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new StorageException("Could not read holidays", e);
        }
    }

    private static List<Holiday> read(ResultSet rows) throws SQLException {
        List<Holiday> holidays = new ArrayList<>();
        while (rows.next()) holidays.add(new Holiday(rows.getObject("date", LocalDate.class), rows.getString("name")));
        return holidays;
    }
}
