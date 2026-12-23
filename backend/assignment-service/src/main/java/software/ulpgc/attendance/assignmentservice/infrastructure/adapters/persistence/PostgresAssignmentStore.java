package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class PostgresAssignmentStore implements AssignmentStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS assignments (id TEXT PRIMARY KEY, employee TEXT, "
            + "department TEXT, schedule_id TEXT NOT NULL, start_date DATE NOT NULL, end_date DATE, "
            + "insertion_order BIGINT GENERATED ALWAYS AS IDENTITY, CHECK ((employee IS NULL) <> (department IS NULL)))";
    private static final String CREATED = "ALTER TABLE assignments ADD COLUMN IF NOT EXISTS created TIMESTAMPTZ, ALTER COLUMN created SET DEFAULT now()";
    private static final String INSERT = "INSERT INTO assignments (id, employee, department, schedule_id, start_date, end_date) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, employee, department, schedule_id, start_date, end_date FROM assignments";
    private final DataSource dataSource;

    public PostgresAssignmentStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(CREATED);
        }
    }

    @Override
    public void save(String id, Assignment assignment) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, id);
            statement.setString(2, assignment.assignee() instanceof Employee employee ? employee.code() : null);
            statement.setString(3, assignment.assignee() instanceof Department department ? department.name() : null);
            statement.setString(4, assignment.scheduleId());
            statement.setObject(5, assignment.start());
            statement.setObject(6, assignment.end().orElse(null));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Could not save assignment " + id, e);
        }
    }

    @Override
    public Optional<Assignment> load(String id) {
        return Optional.ofNullable(query(SELECT + " WHERE id = ?", id).get(id));
    }

    @Override
    public Map<String, Assignment> all() {
        return query(SELECT + " ORDER BY insertion_order");
    }

    private Map<String, Assignment> query(String sql, String... parameters) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new StorageException("Could not read assignments", e);
        }
    }

    private static Map<String, Assignment> read(ResultSet rows) throws SQLException {
        Map<String, Assignment> assignments = new LinkedHashMap<>();
        while (rows.next()) assignments.put(rows.getString("id"), new Assignment(assigneeOf(rows), rows.getString("schedule_id"),
                rows.getObject("start_date", LocalDate.class), Optional.ofNullable(rows.getObject("end_date", LocalDate.class))));
        return assignments;
    }

    private static Assignee assigneeOf(ResultSet rows) throws SQLException {
        String employee = rows.getString("employee");
        return employee != null ? new Employee(employee) : new Department(rows.getString("department"));
    }
}
