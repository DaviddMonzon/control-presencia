package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OnCallScheduleTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final Cycle EVERY_FOUR_DAYS = new Cycle(START, 4);
    private static final TimeSlot WHOLE_DAY = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(24));

    private static OnCallSchedule emergencies() {
        return new OnCallSchedule("Emergencies", EVERY_FOUR_DAYS, WHOLE_DAY);
    }

    @Test
    void worksAWholeDayWhenTheCycleStarts() {
        assertEquals(List.of(new ScheduledPeriod("Emergencies", START.atTime(8, 0), START.plusDays(1).atTime(8, 0))), emergencies().periodsOn(START));
    }

    @Test
    void hasNoPeriodsBetweenTwoGuards() {
        assertEquals(List.of(), emergencies().periodsOn(START.plusDays(2)));
    }

    @Test
    void worksAgainWhenTheCycleStartsAgain() {
        LocalDate day = START.plusDays(4);
        assertEquals(List.of(WHOLE_DAY.on(day, "Emergencies")), emergencies().periodsOn(day));
    }

    @Test
    void rejectsABlankName() {
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule(" ", EVERY_FOUR_DAYS, WHOLE_DAY));
    }

    @Test
    void rejectsAMissingCycle() {
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule("Emergency", null, WHOLE_DAY));
    }

    @Test
    void rejectsAMissingSlot() {
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule("Emergency", EVERY_FOUR_DAYS, null));
    }
}
