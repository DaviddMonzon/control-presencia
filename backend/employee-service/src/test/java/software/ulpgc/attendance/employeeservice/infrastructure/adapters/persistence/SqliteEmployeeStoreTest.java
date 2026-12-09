package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeAlreadyExistsException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeNotFoundException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteEmployeeStoreTest {
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    private final Employee luis = new Employee("E-002", "Luis", "Santana", "Hall",
            LocalDate.of(2025, 9, 15), Optional.of(LocalDate.of(2026, 6, 30)));
    private SqliteEmployeeStore store;

    @BeforeEach
    void setUp() throws SQLException {
        store = new SqliteEmployeeStore(DriverManager.getConnection("jdbc:sqlite::memory:"));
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
    void keepsEmployeesAfterARestart(@TempDir Path folder) throws SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("employees.db");
        try (Connection connection = DriverManager.getConnection(url)) {
            new SqliteEmployeeStore(connection).save(luis);
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            assertEquals(Optional.of(luis), new SqliteEmployeeStore(connection).load("E-002"));
        }
    }
}
