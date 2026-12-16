package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import software.ulpgc.attendance.scheduleservice.architecture.model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresScheduleStoreTest {
    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");
    private final TimeSlot slot = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));
    private final Schedule office = new ContinuousSchedule("Office", EnumSet.of(MONDAY), slot);
    private final Schedule doctor = new OnCallSchedule("Doctor", new Cycle(LocalDate.of(2026, 1, 5), 4), slot);
    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();
    private PostgresScheduleStore store;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS schedules");
        }
        store = new PostgresScheduleStore(dataSource);
    }

    @Test
    void loadsASavedSchedule() {
        store.save("1", office);
        assertEquals(Optional.of(office), store.load("1"));
    }

    @Test
    void returnsNothingForAnUnknownId() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void returnsAllSchedulesInCreationOrder() {
        store.save("b", office);
        store.save("a", doctor);
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
    }

    @Test
    void rejectsADuplicatedId() {
        store.save("1", office);
        assertThrows(IllegalStateException.class, () -> store.save("1", doctor));
    }

    @Test
    void keepsSchedulesAfterARestart() throws SQLException {
        store.save("1", doctor);
        assertEquals(Optional.of(doctor), new PostgresScheduleStore(dataSource).load("1"));
    }
}
