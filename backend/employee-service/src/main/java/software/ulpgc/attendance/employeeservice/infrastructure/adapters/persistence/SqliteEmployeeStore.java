package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeAlreadyExistsException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeNotFoundException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteEmployeeStore implements EmployeeStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS employees (code TEXT PRIMARY KEY COLLATE NOCASE, "
            + "first_name TEXT NOT NULL, last_name TEXT NOT NULL, department TEXT NOT NULL, hired_on TEXT NOT NULL, "
            + "left_on TEXT, created TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)";
    private static final String INSERT = "INSERT INTO employees (first_name, last_name, department, hired_on, left_on, code) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE employees SET first_name = ?, last_name = ?, department = ?, "
            + "hired_on = ?, left_on = ? WHERE code = ?";
    private static final String SELECT = "SELECT code, first_name, last_name, department, hired_on, left_on FROM employees";
    private static final int SQLITE_CONSTRAINT = 19;
    private final Connection connection;

    public SqliteEmployeeStore(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
        }
    }

    @Override
    public synchronized void save(Employee employee) {
        write(INSERT, employee);
    }

    @Override
    public synchronized void update(Employee employee) {
        write(UPDATE, employee);
    }

    @Override
    public synchronized Optional<Employee> load(String code) {
        return query(SELECT + " WHERE code = ?", code).stream().findFirst();
    }

    @Override
    public synchronized List<Employee> all() {
        return query(SELECT + " ORDER BY created, rowid");
    }

    private void write(String sql, Employee employee) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.firstName());
            statement.setString(2, employee.lastName());
            statement.setString(3, employee.department());
            statement.setString(4, employee.hiredOn().toString());
            statement.setString(5, employee.leftOn().map(LocalDate::toString).orElse(null));
            statement.setString(6, employee.code());
            if (statement.executeUpdate() == 0) throw new EmployeeNotFoundException(employee.code());
        } catch (SQLException e) {
            if (e.getErrorCode() == SQLITE_CONSTRAINT) throw new EmployeeAlreadyExistsException(employee.code());
            throw new RuntimeException("Could not write employee " + employee.code(), e);
        }
    }

    private List<Employee> query(String sql, String... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new RuntimeException("Could not read employees", e);
        }
    }

    private static List<Employee> read(ResultSet rows) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        while (rows.next()) employees.add(new Employee(rows.getString("code"), rows.getString("first_name"),
                rows.getString("last_name"), rows.getString("department"), LocalDate.parse(rows.getString("hired_on")),
                Optional.ofNullable(rows.getString("left_on")).map(LocalDate::parse)));
        return employees;
    }
}
