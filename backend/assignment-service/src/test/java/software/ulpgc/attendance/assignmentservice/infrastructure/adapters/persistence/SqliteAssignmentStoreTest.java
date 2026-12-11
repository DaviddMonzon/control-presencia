package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.AssignmentNotFoundException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SqliteAssignmentStoreTest {
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private final Assignment ana = new Assignment(new Employee("E-001"), "office", JANUARY_1, Optional.empty());
    private final Assignment kitchen =
            new Assignment(new Department("Kitchen"), "restaurant", JANUARY_1, Optional.of(LocalDate.of(2026, 1, 31)));
    private SqliteAssignmentStore store;

    @BeforeEach
    void setUp() throws SQLException {
        store = new SqliteAssignmentStore(DriverManager.getConnection("jdbc:sqlite::memory:"));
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
    void updatesAnAssignment() {
        store.save("1", ana);
        Assignment closed = ana.closedBefore(LocalDate.of(2026, 3, 1));
        store.update("1", closed);
        assertEquals(Optional.of(closed), store.load("1"));
    }

    @Test
    void cannotUpdateAnUnknownAssignment() {
        assertThrows(AssignmentNotFoundException.class, () -> store.update("unknown", ana));
    }

    @Test
    void rejectsADuplicatedId() {
        store.save("1", ana);
        assertThrows(IllegalStateException.class, () -> store.save("1", kitchen));
    }

    @Test
    void keepsAssignmentsAfterARestart(@TempDir Path folder) throws SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("assignments.db");
        try (Connection connection = DriverManager.getConnection(url)) {
            new SqliteAssignmentStore(connection).save("1", kitchen);
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            assertEquals(Optional.of(kitchen), new SqliteAssignmentStore(connection).load("1"));
        }
    }
}
