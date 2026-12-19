package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContinuousScheduleTest {
    private static final LocalDate A_MONDAY = LocalDate.of(2026, 12, 7);
    private static final LocalDate A_SUNDAY = LocalDate.of(2026, 12, 13);
    private static final TimeSlot OFFICE_HOURS = TimeSlot.at(8, 0).lasting(Duration.ofHours(7));
    private final Schedule office = new ContinuousSchedule("Office", Set.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY), OFFICE_HOURS);

    @Test
    void worksItsSlotOnAWorkingDay() {
        assertEquals(List.of(OFFICE_HOURS.on(A_MONDAY, "Office")), office.periodsOn(A_MONDAY));
    }

    @Test
    void hasNoPeriodsOnADayOff() {
        assertEquals(List.of(), office.periodsOn(A_SUNDAY));
    }

    @Test
    void ignoresChangesToTheDaysAfterCreation() {
        Set<DayOfWeek> days = new HashSet<>(Set.of(MONDAY));
        Schedule schedule = new ContinuousSchedule("Office", days, OFFICE_HOURS);
        days.add(SUNDAY);
        assertEquals(List.of(), schedule.periodsOn(A_SUNDAY));
    }

    @Test
    void rejectsABlankName() {
        assertThrows(IllegalArgumentException.class, () -> new ContinuousSchedule(" ", Set.of(MONDAY), OFFICE_HOURS));
    }

    @Test
    void rejectsNoWorkingDays() {
        assertThrows(IllegalArgumentException.class, () -> new ContinuousSchedule("Office", Set.of(), OFFICE_HOURS));
    }

    @Test
    void rejectsMissingDays() {
        assertThrows(IllegalArgumentException.class, () -> new ContinuousSchedule("Office", null, OFFICE_HOURS));
    }

    @Test
    void rejectsAMissingSlot() {
        assertThrows(IllegalArgumentException.class, () -> new ContinuousSchedule("Office", Set.of(MONDAY), null));
    }

    @Test
    void keepsTheNameWithoutSurroundingSpaces() {
        assertEquals("Office", new ContinuousSchedule(" Office ", Set.of(DayOfWeek.MONDAY), TimeSlot.at(8, 0).lasting(Duration.ofHours(7))).name());
    }
}
