package software.ulpgc.attendance.scheduleservice.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.*;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SampleSchedulesTest {
    @Test
    void addsOneScheduleOfEachTypeToAnEmptyStore() {
        InMemoryScheduleStore store = new InMemoryScheduleStore();
        new SampleSchedules().addTo(store);
        assertEquals(Set.of(ContinuousSchedule.class, SplitSchedule.class, RotatingSchedule.class, OnCallSchedule.class), typesIn(store));
    }

    @Test
    void doesNotTouchAStoreWithSchedules() {
        InMemoryScheduleStore store = new InMemoryScheduleStore();
        store.save("1", new ContinuousSchedule("Mine", EnumSet.of(MONDAY), new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7))));
        new SampleSchedules().addTo(store);
        assertEquals(List.of("1"), List.copyOf(store.all().keySet()));
    }

    private static Set<Class<?>> typesIn(InMemoryScheduleStore store) {
        return store.all().values().stream().map(Object::getClass).collect(Collectors.toSet());
    }
}
