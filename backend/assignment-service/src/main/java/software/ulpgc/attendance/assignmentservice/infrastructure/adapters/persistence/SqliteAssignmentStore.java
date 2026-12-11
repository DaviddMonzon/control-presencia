package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.AssignmentNotFoundException;

import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SqliteAssignmentStore implements AssignmentStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS assignments (id TEXT PRIMARY KEY, employee TEXT, "
            + "department TEXT, schedule_id TEXT NOT NULL, start_date TEXT NOT NULL, end_date TEXT, "
            + "created TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, CHECK ((employee IS NULL) <> (department IS NULL)))";
    private static final String INSERT = "INSERT INTO assignments (employee, department, schedule_id, start_date, end_date, id) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE assignments SET employee = ?, department = ?, schedule_id = ?, "
            + "start_date = ?, end_date = ? WHERE id = ?";
    private static final String SELECT = "SELECT id, employee, department, schedule_id, start_date, end_date FROM assignments";
    private final Connection connection;

    public SqliteAssignmentStore(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
        }
    }

    @Override
    public synchronized void save(String id, Assignment assignment) {
        write(INSERT, id, assignment);
    }

    @Override
    public synchronized void update(String id, Assignment assignment) {
        write(UPDATE, id, assignment);
    }

    @Override
    public synchronized Optional<Assignment> load(String id) {
        return Optional.ofNullable(query(SELECT + " WHERE id = ?", id).get(id));
    }

    @Override
    public synchronized Map<String, Assignment> all() {
        return query(SELECT + " ORDER BY created, rowid");
    }

    private void write(String sql, String id, Assignment assignment) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assignment.assignee() instanceof Employee employee ? employee.code() : null);
            statement.setString(2, assignment.assignee() instanceof Department department ? department.name() : null);
            statement.setString(3, assignment.scheduleId());
            statement.setString(4, assignment.start().toString());
            statement.setString(5, assignment.end().map(LocalDate::toString).orElse(null));
            statement.setString(6, id);
            if (statement.executeUpdate() == 0) throw new AssignmentNotFoundException(id);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not write assignment " + id, e);
        }
    }

    private Map<String, Assignment> query(String sql, String... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read assignments", e);
        }
    }

    private static Map<String, Assignment> read(ResultSet rows) throws SQLException {
        Map<String, Assignment> assignments = new LinkedHashMap<>();
        while (rows.next()) assignments.put(rows.getString("id"), new Assignment(assigneeOf(rows), rows.getString("schedule_id"),
                LocalDate.parse(rows.getString("start_date")), Optional.ofNullable(rows.getString("end_date")).map(LocalDate::parse)));
        return assignments;
    }

    private static Assignee assigneeOf(ResultSet rows) throws SQLException {
        String employee = rows.getString("employee");
        return employee != null ? new Employee(employee) : new Department(rows.getString("department"));
    }
}
