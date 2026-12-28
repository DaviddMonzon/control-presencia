package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresAssignmentStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private final Assignment ana = new Assignment(new Employee("E-001"), "office", JANUARY_1, Optional.empty());
    private final Assignment kitchen =
            new Assignment(new Department("Kitchen"), "restaurant", JANUARY_1, Optional.of(LocalDate.of(2026, 1, 31)));
    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();
    private PostgresAssignmentStore store;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS assignments");
        }
        store = new PostgresAssignmentStore(dataSource);
    }

    @Test
    void loadsSavedEmployeeAndDepartmentAssignments() {
        store.save("1", ana);
        store.save("2", kitchen);
        assertEquals(Optional.of(ana), store.load("1"));
        assertEquals(Optional.of(kitchen), store.load("2"));
    }

    @Test
    void returnsNothingForAnUnknownId() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void returnsAllAssignmentsInCreationOrder() {
        store.save("b", ana);
        store.save("a", kitchen);
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
    }

    @Test
    void rejectsADuplicatedId() {
        store.save("1", ana);
        assertThrows(StorageException.class, () -> store.save("1", kitchen));
    }

    @Test
    void keepsAssignmentsAfterARestart() throws SQLException {
        store.save("1", kitchen);
        assertEquals(Optional.of(kitchen), new PostgresAssignmentStore(dataSource).load("1"));
    }

    private boolean isTrue(String condition) throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT bool_and(" + condition + ") FROM assignments")) {
            return rows.next() && rows.getBoolean(1);
        }
    }

    @Test
    void recordsWhenEachRowWasRegistered() throws SQLException {
        store.save("1", ana);
        assertTrue(isTrue("created BETWEEN now() - INTERVAL '1 minute' AND now()"));
    }

    @Test
    void rowsFromBeforeTheRegistrationTimeKeepItUnknown() throws SQLException {
        store.save("1", ana);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE assignments DROP COLUMN created");
        }
        new PostgresAssignmentStore(dataSource);
        assertTrue(isTrue("created IS NULL"));
    }
}
