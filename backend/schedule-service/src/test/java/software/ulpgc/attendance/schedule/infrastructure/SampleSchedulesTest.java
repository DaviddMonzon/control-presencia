package software.ulpgc.attendance.schedule.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SampleSchedulesTest {
    @Test
    void should_add_three_schedules_to_empty_store() {
        InMemoryScheduleStore store = new InMemoryScheduleStore();
        new SampleSchedules().addTo(store);
        assertEquals(3, store.all().size());
    }

    @Test
    void should_not_touch_store_with_schedules() {
        InMemoryScheduleStore store = new InMemoryScheduleStore();
        store.save("1", new ContinuousSchedule("Mine", EnumSet.of(MONDAY), new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7))));
        new SampleSchedules().addTo(store);
        assertEquals(List.of("1"), List.copyOf(store.all().keySet()));
    }
}
