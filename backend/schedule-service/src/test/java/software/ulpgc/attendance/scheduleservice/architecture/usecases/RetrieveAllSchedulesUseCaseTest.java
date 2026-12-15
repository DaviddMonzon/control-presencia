package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Map;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveAllSchedulesUseCaseTest {
    private static final Schedule OFFICE = new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7)));
    private static final Schedule WEEKEND = new ContinuousSchedule("Weekend", EnumSet.of(SATURDAY, SUNDAY), new TimeSlot(LocalTime.of(9, 0), Duration.ofHours(6)));

    private final InMemoryScheduleStore store = new InMemoryScheduleStore();
    private final RetrieveAllSchedulesUseCase useCase = new RetrieveAllSchedulesUseCase(store);

    @Test
    void retrievesEveryStoredSchedule() {
        store.save("office", OFFICE);
        store.save("weekend", WEEKEND);
        assertEquals(Map.of("office", OFFICE, "weekend", WEEKEND), useCase.execute());
    }

    @Test
    void retrievesNothingWhenThereAreNoSchedules() {
        assertEquals(Map.of(), useCase.execute());
    }
}
