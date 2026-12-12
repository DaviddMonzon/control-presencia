package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class SqliteClockingStoreTest {
    private final Clocking entry = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), IN, TERMINAL);
    private final Clocking exit = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 15, 30, 15), OUT, MOBILE);
    private SqliteClockingStore store;

    @BeforeEach
    void setUp() throws SQLException {
        store = new SqliteClockingStore(DriverManager.getConnection("jdbc:sqlite::memory:"));
    }

    @Test
    void loadsSavedClockings() {
        store.save("1", entry);
        store.save("2", exit);
        assertEquals(Optional.of(entry), store.load("1"));
        assertEquals(Optional.of(exit), store.load("2"));
    }

    @Test
    void returnsNothingForAnUnknownId() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void returnsAllClockingsInRegistrationOrder() {
        store.save("b", exit);
        store.save("a", entry);
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
    }

    @Test
    void rejectsADuplicatedId() {
        store.save("1", entry);
        assertThrows(IllegalStateException.class, () -> store.save("1", exit));
    }

    @Test
    void returnsTheLastClockingOfAnEmployeeIgnoringCase() {
        store.save("exit", exit);
        store.save("entry", entry);
        store.save("other", new Clocking("E-002", LocalDateTime.of(2026, 1, 6, 8, 0), IN, TERMINAL));
        assertEquals(Optional.of(exit), store.lastOf("e-001"));
        assertEquals(Optional.empty(), store.lastOf("E-999"));
    }

    @Test
    void ordersTimesWithAndWithoutSecondsCorrectly() {
        Clocking later = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 8, 0, 30), OUT, TERMINAL);
        store.save("later", later);
        store.save("entry", entry);
        assertEquals(Optional.of(later), store.lastOf("E-001"));
    }

    @Test
    void returnsTheClockingsOfAnEmployeeFromTheStartUpToTheEndSortedByTime() {
        LocalDateTime monday = LocalDateTime.of(2026, 1, 5, 0, 0);
        store.save("exit", exit);
        store.save("entry", entry);
        store.save("next-day", new Clocking("E-001", monday.plusDays(1), IN, TERMINAL));
        store.save("other", new Clocking("E-002", monday.withHour(9), IN, TERMINAL));
        assertEquals(List.of("entry", "exit"), List.copyOf(store.of("e-001", monday, monday.plusDays(1)).keySet()));
        assertEquals(List.of("entry"), List.copyOf(store.of("E-001", entry.time(), exit.time()).keySet()));
    }

    @Test
    void keepsClockingsAfterARestart(@TempDir Path folder) throws SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("clockings.db");
        try (Connection connection = DriverManager.getConnection(url)) {
            new SqliteClockingStore(connection).save("1", exit);
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            assertEquals(Optional.of(exit), new SqliteClockingStore(connection).load("1"));
        }
    }
}
