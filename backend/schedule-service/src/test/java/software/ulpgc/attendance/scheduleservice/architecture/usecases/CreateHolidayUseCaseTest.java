package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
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

class CreateHolidayUseCaseTest {
    private static final Holiday CHRISTMAS = new Holiday(LocalDate.of(2026, 12, 25), "Christmas");
    private final InMemoryScheduleStore schedules = new InMemoryScheduleStore();
    private final InMemoryHolidayStore holidays = new InMemoryHolidayStore();
    private final CreateHolidayUseCase useCase = new CreateHolidayUseCase(schedules, holidays);

    @BeforeEach
    void setUp() {
        schedules.save("office", new ContinuousSchedule("Office", EnumSet.of(FRIDAY), TimeSlot.at(8, 0).lasting(Duration.ofHours(7))));
    }

    @Test
    void addsTheHolidayToTheSchedule() {
        useCase.execute("office", CHRISTMAS);
        assertEquals(List.of(CHRISTMAS), holidays.of("office"));
    }

    @Test
    void rejectsAnUnknownSchedule() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("unknown", CHRISTMAS));
        assertEquals(List.of(), holidays.of("unknown"));
    }

    @Test
    void rejectsTheSameDateTwice() {
        useCase.execute("office", CHRISTMAS);
        assertThrows(HolidayAlreadyExistsException.class, () -> useCase.execute("office", new Holiday(CHRISTMAS.date(), "Other")));
    }
}
