package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.architecture.usecases.IncoherentClockingException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

@Testcontainers
class PostgresClockingStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Clocking entry = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL);
    private final Clocking exit = Clocking.out("E-001", LocalDateTime.of(2026, 1, 5, 15, 30, 15), MOBILE);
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

    private SealedClocking save(String id, Clocking clocking) {
        List<SealedClocking> chain = store.chainOf(clocking.employee()).links();
        SealedClocking sealed = SealedClocking.of(id, clocking, chain.isEmpty() ? Seal.initial() : chain.getLast().seal());
        store.save(sealed);
        return sealed;
    }

    @Test
    void loadsSavedClockings() {
        save("1", entry);
        save("2", exit);
        assertEquals(Optional.of(entry), store.load("1"));
        assertEquals(Optional.of(exit), store.load("2"));
    }

    @Test
    void returnsNothingForAnUnknownId() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void returnsAllClockingsInRegistrationOrder() {
        save("b", exit);
        save("a", entry);
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
    }

    @Test
    void rejectsADuplicatedId() {
        save("1", entry);
        assertThrows(StorageException.class, () -> save("1", exit));
    }

    @Test
    void returnsTheLastRegisteredClockingOfAnEmployeeIgnoringCase() {
        save("exit", exit);
        save("entry", entry);
        save("other", Clocking.in("E-002", LocalDateTime.of(2026, 1, 6, 8, 0), TERMINAL));
        assertEquals(Optional.of(entry), store.lastOf("e-001").map(SealedClocking::clocking));
        assertEquals(Optional.empty(), store.lastOf("E-999"));
    }

    @Test
    void returnsTheClockingsJustBeforeAndJustAfterATime() {
        save("exit", exit);
        save("entry", entry);
        save("other", Clocking.in("E-002", entry.time().plusHours(1), TERMINAL));
        LocalDateTime noon = entry.time().withHour(12);
        assertEquals(Optional.of(entry), store.previousOf("e-001", noon));
        assertEquals(Optional.of(exit), store.nextOf("e-001", noon));
        assertEquals(Optional.of(entry), store.previousOf("E-001", entry.time()));
        assertEquals(Optional.empty(), store.nextOf("E-001", exit.time()));
        assertEquals(Optional.empty(), store.previousOf("E-001", entry.time().minusSeconds(1)));
    }

    @Test
    void ordersTimesWithAndWithoutSecondsCorrectly() {
        Clocking later = Clocking.out("E-001", LocalDateTime.of(2026, 1, 5, 8, 0, 30), TERMINAL);
        save("later", later);
        save("entry", entry);
        assertEquals(Optional.of(later), store.previousOf("E-001", later.time().plusHours(1)));
    }

    @Test
    void returnsTheClockingsOfAnEmployeeFromTheStartUpToTheEndSortedByTime() {
        LocalDateTime monday = LocalDateTime.of(2026, 1, 5, 0, 0);
        save("exit", exit);
        save("entry", entry);
        save("next-day", Clocking.in("E-001", monday.plusDays(1), TERMINAL));
        save("other", Clocking.in("E-002", monday.withHour(9), TERMINAL));
        assertEquals(List.of("entry", "exit"), List.copyOf(store.of("e-001", monday, monday.plusDays(1)).keySet()));
        assertEquals(List.of("entry"), List.copyOf(store.of("E-001", entry.time(), exit.time()).keySet()));
    }

    @Test
    void returnsTheLastClockingWithItsSeals() {
        SealedClocking first = save("entry", entry);
        SealedClocking second = save("exit", exit);
        assertEquals(Optional.of(second), store.lastOf("E-001"));
        assertEquals(first.seal(), second.previous());
    }

    @Test
    void returnsTheSealedClockingsOfAnEmployeeInAPeriodSortedByTime() {
        SealedClocking first = save("entry", entry);
        SealedClocking second = save("exit", exit);
        save("other", Clocking.in("E-002", entry.time(), TERMINAL));
        assertEquals(List.of(first, second), store.sealedOf("e-001", entry.time(), exit.time().plusSeconds(1)));
        assertEquals(List.of(), store.sealedOf("E-001", exit.time().plusSeconds(1), exit.time().plusDays(1)));
    }

    @Test
    void returnsTheChainOfAnEmployeeInRegistrationOrder() {
        SealedClocking first = save("entry", entry);
        save("other", Clocking.in("E-002", entry.time(), TERMINAL));
        SealedClocking second = save("exit", exit);
        ClockingChain chain = store.chainOf("e-001");
        assertEquals(List.of(first, second), chain.links());
        assertTrue(chain.isIntact());
        assertEquals(List.of(), store.chainOf("E-999").links());
    }

    @Test
    void rejectsTwoClockingsOfTheSameEmployeeAfterTheSameSeal() {
        store.save(SealedClocking.of("1", entry, Seal.initial()));
        assertThrows(IncoherentClockingException.class, () -> store.save(SealedClocking.of("2", exit, Seal.initial())));
        assertDoesNotThrow(() -> store.save(SealedClocking.of("3", Clocking.in("e-002", entry.time(), TERMINAL), Seal.initial())));
    }

    @Test
    void detectsAClockingChangedInTheDatabase() throws SQLException {
        save("entry", entry);
        save("exit", exit);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("UPDATE clockings SET time = time - INTERVAL '1 hour' WHERE id = 'exit'");
        }
        assertEquals(Optional.of("exit"), store.chainOf("E-001").firstBrokenLink().map(SealedClocking::id));
    }

    @Test
    void detectsASealReplacedInTheDatabase() throws SQLException {
        save("entry", entry);
        save("exit", exit);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("UPDATE clockings SET seal = 'x' WHERE id = 'entry'");
        }
        assertEquals(Optional.of("entry"), store.chainOf("E-001").firstBrokenLink().map(SealedClocking::id));
        assertEquals(2, store.of("E-001", entry.time(), exit.time().plusSeconds(1)).size());
    }

    @Test
    void keepsClockingsAfterARestart() throws SQLException {
        SealedClocking sealed = save("1", exit);
        assertEquals(Optional.of(exit), new PostgresClockingStore(dataSource).load("1"));
        assertEquals(Optional.of(sealed), new PostgresClockingStore(dataSource).lastOf("E-001"));
    }

    private boolean isTrue(String condition) throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT bool_and(" + condition + ") FROM clockings")) {
            return rows.next() && rows.getBoolean(1);
        }
    }

    @Test
    void recordsWhenEachRowWasRegistered() throws SQLException {
        save("1", entry);
        assertTrue(isTrue("created BETWEEN now() - INTERVAL '1 minute' AND now()"));
    }

    @Test
    void rowsFromBeforeTheRegistrationTimeKeepItUnknown() throws SQLException {
        save("1", entry);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE clockings DROP COLUMN created");
        }
        new PostgresClockingStore(dataSource);
        assertTrue(isTrue("created IS NULL"));
    }
}
