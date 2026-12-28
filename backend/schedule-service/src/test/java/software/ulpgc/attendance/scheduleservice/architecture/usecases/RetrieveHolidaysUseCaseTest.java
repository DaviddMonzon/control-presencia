package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryHolidayStore;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import static java.time.DayOfWeek.FRIDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveHolidaysUseCaseTest {
    private final InMemoryScheduleStore schedules = new InMemoryScheduleStore();
    private final InMemoryHolidayStore holidays = new InMemoryHolidayStore();
    private final RetrieveHolidaysUseCase useCase = new RetrieveHolidaysUseCase(schedules, holidays);

    @Test
    void retrievesTheHolidaysOfOneSchedule() {
        Holiday christmas = new Holiday(LocalDate.of(2026, 12, 25), "Christmas");
        schedules.save("office", new ContinuousSchedule("Office", EnumSet.of(FRIDAY), TimeSlot.at(8, 0).lasting(Duration.ofHours(7))));
        holidays.save("office", christmas);
        holidays.save("shop", new Holiday(LocalDate.of(2027, 1, 1), "New Year"));
        assertEquals(List.of(christmas), useCase.execute("office"));
    }

    @Test
    void rejectsAnUnknownSchedule() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("unknown"));
    }
}
