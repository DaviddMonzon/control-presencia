package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.HolidayAlreadyExistsException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresHolidayStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final Holiday christmas = new Holiday(LocalDate.of(2026, 12, 25), "Christmas");
    private final Holiday newYear = new Holiday(LocalDate.of(2027, 1, 1), "New Year");
    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();
    private PostgresHolidayStore store;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS holidays");
        }
        store = new PostgresHolidayStore(dataSource);
    }

    @Test
    void returnsTheHolidaysOfAScheduleByDate() {
        store.save("office", newYear);
        store.save("office", christmas);
        store.save("shop", newYear);
        assertEquals(List.of(christmas, newYear), store.of("office"));
    }

    @Test
    void returnsNothingForAScheduleWithoutHolidays() {
        assertEquals(List.of(), store.of("office"));
    }

    @Test
    void rejectsTheSameDateTwiceInTheSameSchedule() {
        store.save("office", christmas);
        assertThrows(HolidayAlreadyExistsException.class, () -> store.save("office", new Holiday(christmas.date(), "Other")));
    }

    @Test
    void keepsHolidaysAfterARestart() throws SQLException {
        store.save("office", christmas);
        assertEquals(List.of(christmas), new PostgresHolidayStore(dataSource).of("office"));
    }

    @Test
    void recordsWhenEachRowWasRegistered() throws SQLException {
        store.save("office", christmas);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT created BETWEEN now() - INTERVAL '1 minute' AND now() FROM holidays")) {
            assertTrue(rows.next() && rows.getBoolean(1));
        }
    }
}
