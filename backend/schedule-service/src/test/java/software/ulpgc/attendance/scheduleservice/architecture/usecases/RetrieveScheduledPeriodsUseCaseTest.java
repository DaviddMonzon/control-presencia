package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveScheduledPeriodsUseCaseTest {
    private static final TimeSlot MORNING = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));
    private static final Schedule OFFICE = new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), MORNING);
    private static final LocalDate A_MONDAY = LocalDate.of(2026, 12, 7);
    private static final LocalDate A_SUNDAY = LocalDate.of(2026, 12, 6);

    private final InMemoryScheduleStore store = new InMemoryScheduleStore();
    private final RetrieveScheduledPeriodsUseCase useCase = new RetrieveScheduledPeriodsUseCase(store);

    @Test
    void retrievesThePeriodsOfARange() {
        store.save("office", OFFICE);
        assertEquals(List.of(MORNING.on(A_MONDAY, "Office")), useCase.execute("office", A_MONDAY.atStartOfDay(), A_MONDAY.plusDays(1).atStartOfDay()));
    }

    @Test
    void retrievesNoPeriodsOnADayOff() {
        store.save("office", OFFICE);
        assertEquals(List.of(), useCase.execute("office", A_SUNDAY.atStartOfDay(), A_SUNDAY.plusDays(1).atStartOfDay()));
    }

    @Test
    void rejectsAnUnknownSchedule() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("unknown", A_MONDAY.atStartOfDay(), A_MONDAY.plusDays(1).atStartOfDay()));
    }

    @Test
    void rangeCannotBeLongerThanAMonth() {
        store.save("office", OFFICE);
        assertEquals(23, useCase.execute("office", A_MONDAY.atStartOfDay(), A_MONDAY.plusDays(31).atStartOfDay()).size());
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute("office", A_MONDAY.atStartOfDay(), A_MONDAY.plusDays(31).atStartOfDay().plusMinutes(1)));
    }
}
