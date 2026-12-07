package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.*;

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
    void should_load_saved_schedule() {
        store.save("1", office);
        assertEquals(Optional.of(office), store.load("1"));
    }

    @Test
    void should_return_empty_for_unknown_id() {
        assertEquals(Optional.empty(), store.load("unknown"));
    }

    @Test
    void should_return_all_schedules_in_creation_order() {
        store.save("b", office);
        store.save("a", doctor);
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
    }

    @Test
    void should_reject_duplicated_id() {
        store.save("1", office);
        assertThrows(IllegalStateException.class, () -> store.save("1", doctor));
    }
}
