package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeAlreadyExistsException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeNotFoundException;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresEmployeeStore implements EmployeeStore {
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS employees (code TEXT PRIMARY KEY, "
            + "first_name TEXT NOT NULL, last_name TEXT NOT NULL, department TEXT NOT NULL, hired_on DATE NOT NULL, "
            + "left_on DATE, insertion_order BIGINT GENERATED ALWAYS AS IDENTITY)";
    private static final String CREATED = "ALTER TABLE employees ADD COLUMN IF NOT EXISTS created TIMESTAMPTZ, "
            + "ALTER COLUMN created SET DEFAULT now(), ADD COLUMN IF NOT EXISTS updated TIMESTAMPTZ";
    private static final String INDEX = "CREATE UNIQUE INDEX IF NOT EXISTS employees_by_code ON employees (lower(code))";
    private static final String INSERT = "INSERT INTO employees (first_name, last_name, department, hired_on, left_on, code) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE employees SET first_name = ?, last_name = ?, department = ?, "
            + "hired_on = ?, left_on = ?, updated = now() WHERE lower(code) = lower(?)";
    private static final String SELECT = "SELECT code, first_name, last_name, department, hired_on, left_on FROM employees";
    private static final String UNIQUE_VIOLATION = "23505";
    private final DataSource dataSource;

    public PostgresEmployeeStore(DataSource dataSource) throws SQLException {
        this.dataSource = dataSource;
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            statement.execute(CREATED);
            statement.execute(INDEX);
        }
    }

    @Override
    public void save(Employee employee) {
        write(INSERT, employee);
    }

    @Override
    public void update(Employee employee) {
        write(UPDATE, employee);
    }

    @Override
    public Optional<Employee> load(String code) {
        return query(SELECT + " WHERE lower(code) = lower(?)", code).stream().findFirst();
    }

    @Override
    public List<Employee> all() {
        return query(SELECT + " ORDER BY insertion_order");
    }

    private void write(String sql, Employee employee) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.firstName());
            statement.setString(2, employee.lastName());
            statement.setString(3, employee.department());
            statement.setObject(4, employee.hiredOn());
            statement.setObject(5, employee.leftOn().orElse(null));
            statement.setString(6, employee.code());
            if (statement.executeUpdate() == 0) throw new EmployeeNotFoundException(employee.code());
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) throw new EmployeeAlreadyExistsException(employee.code());
            throw new StorageException("Could not write employee " + employee.code(), e);
        }
    }

    private List<Employee> query(String sql, String... parameters) {
        try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            return read(statement.executeQuery());
        } catch (SQLException e) {
            throw new StorageException("Could not read employees", e);
        }
    }

    private static List<Employee> read(ResultSet rows) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        while (rows.next()) employees.add(new Employee(rows.getString("code"), rows.getString("first_name"),
                rows.getString("last_name"), rows.getString("department"), rows.getObject("hired_on", LocalDate.class),
                Optional.ofNullable(rows.getObject("left_on", LocalDate.class))));
        return employees;
    }
}
