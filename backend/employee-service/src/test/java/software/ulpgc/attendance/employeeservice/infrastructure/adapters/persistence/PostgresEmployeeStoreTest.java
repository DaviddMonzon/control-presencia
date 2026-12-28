package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeAlreadyExistsException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeNotFoundException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class PostgresEmployeeStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    private final Employee luis = new Employee("E-002", "Luis", "Santana", "Hall",
            LocalDate.of(2025, 9, 15), Optional.of(LocalDate.of(2026, 6, 30)));
    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();
    private PostgresEmployeeStore store;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS employees");
        }
        store = new PostgresEmployeeStore(dataSource);
    }

    @Test
    void loadsSavedEmployeesWithAndWithoutLeavingDate() {
        store.save(ana);
        store.save(luis);
        assertEquals(Optional.of(ana), store.load("E-001"));
        assertEquals(Optional.of(luis), store.load("E-002"));
    }

    @Test
    void returnsNothingForAnUnknownCode() {
        assertEquals(Optional.empty(), store.load("E-999"));
    }

    @Test
    void loadIgnoresCase() {
        store.save(ana);
        assertEquals(Optional.of(ana), store.load("e-001"));
    }

    @Test
    void returnsAllEmployeesInCreationOrder() {
        store.save(luis);
        store.save(ana);
        assertEquals(List.of(luis, ana), store.all());
    }

    @Test
    void rejectsSavingATakenCodeEvenWithDifferentCase() {
        store.save(ana);
        Employee other = new Employee("e-001", "Luis", "Santana", "Hall", LocalDate.of(2025, 9, 15), Optional.empty());
        assertThrows(EmployeeAlreadyExistsException.class, () -> store.save(other));
        assertEquals(List.of(ana), store.all());
    }

    @Test
    void updateChangesTheEmployeeInItsPlace() {
        store.save(ana);
        store.save(luis);
        Employee terminated = ana.terminatedOn(LocalDate.of(2026, 12, 31));
        store.update(terminated);
        assertEquals(List.of(terminated, luis), store.all());
    }

    @Test
    void updatingAnUnknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> store.update(ana));
    }

    @Test
    void keepsEmployeesAfterARestart() throws SQLException {
        store.save(luis);
        assertEquals(Optional.of(luis), new PostgresEmployeeStore(dataSource).load("E-002"));
    }

    private boolean isTrue(String condition) throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT bool_and(" + condition + ") FROM employees")) {
            return rows.next() && rows.getBoolean(1);
        }
    }

    @Test
    void recordsWhenEachRowWasRegistered() throws SQLException {
        store.save(ana);
        assertTrue(isTrue("created BETWEEN now() - INTERVAL '1 minute' AND now()"));
    }

    @Test
    void rowsFromBeforeTheRegistrationTimeKeepItUnknown() throws SQLException {
        store.save(ana);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE employees DROP COLUMN created");
        }
        new PostgresEmployeeStore(dataSource);
        assertTrue(isTrue("created IS NULL"));
    }

    @Test
    void recordsWhenATerminationWasRegistered() throws SQLException {
        store.save(ana);
        assertTrue(isTrue("updated IS NULL"));
        store.update(ana.terminatedOn(LocalDate.of(2026, 12, 31)));
        assertTrue(isTrue("updated > created"));
    }
}
