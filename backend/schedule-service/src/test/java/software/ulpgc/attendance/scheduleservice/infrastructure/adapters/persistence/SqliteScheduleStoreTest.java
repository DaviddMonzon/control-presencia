package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.scheduleservice.architecture.model.*;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.*;

class SqliteScheduleStoreTest {
    private final TimeSlot slot = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));
    private final Schedule office = new ContinuousSchedule("Office", EnumSet.of(MONDAY), slot);
    private final Schedule doctor = new OnCallSchedule("Doctor", new Cycle(LocalDate.of(2026, 1, 5), 4), slot);
    private SqliteScheduleStore store;

    @BeforeEach
    void setUp() throws SQLException {
        store = new SqliteScheduleStore(DriverManager.getConnection("jdbc:sqlite::memory:"));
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
    void keepsSchedulesAfterARestart(@TempDir Path folder) throws SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("schedules.db");
        try (Connection connection = DriverManager.getConnection(url)) {
            new SqliteScheduleStore(connection).save("1", doctor);
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            assertEquals(Optional.of(doctor), new SqliteScheduleStore(connection).load("1"));
        }
    }
}
