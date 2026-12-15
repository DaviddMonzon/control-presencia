package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalTime;
import java.util.EnumSet;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveScheduleUseCaseTest {
    private static final Schedule OFFICE = new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7)));

    private final InMemoryScheduleStore store = new InMemoryScheduleStore();
    private final RetrieveScheduleUseCase useCase = new RetrieveScheduleUseCase(store);

    @Test
    void retrievesAStoredSchedule() {
        store.save("office", OFFICE);
        assertEquals(OFFICE, useCase.execute("office"));
    }

    @Test
    void rejectsAnUnknownId() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("unknown"));
    }

    @Test
    void namesTheMissingIdInTheError() {
        assertEquals("Schedule not found: unknown", assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("unknown")).getMessage());
    }
}
