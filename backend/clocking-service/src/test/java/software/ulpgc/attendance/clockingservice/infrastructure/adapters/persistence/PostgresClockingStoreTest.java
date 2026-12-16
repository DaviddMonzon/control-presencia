package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

@Testcontainers
class PostgresClockingStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Clocking entry = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), IN, TERMINAL);
    private final Clocking exit = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 15, 30, 15), OUT, MOBILE);
    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();
    private PostgresClockingStore store;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS clockings");
        }
        store = new PostgresClockingStore(dataSource);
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
    void keepsClockingsAfterARestart() throws SQLException {
        store.save("1", exit);
        assertEquals(Optional.of(exit), new PostgresClockingStore(dataSource).load("1"));
    }
}
