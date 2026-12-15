package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScheduleTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final Shift MORNING = new Shift("Morning", new TimeSlot(LocalTime.of(7, 0), Duration.ofHours(8)));
    private static final Shift NIGHT = new Shift("Night", new TimeSlot(LocalTime.of(22, 0), Duration.ofHours(8)));
    private static final Schedule WARD = new RotatingSchedule("Ward", START, List.of(Optional.of(NIGHT), Optional.of(MORNING), Optional.empty()));

    @Test
    void includesANightShiftThatStartedTheDayBefore() {
        LocalDateTime twoInTheMorning = START.plusDays(1).atTime(2, 0);
        assertEquals(List.of(NIGHT.slot().on(START, "Night")), WARD.periodsBetween(twoInTheMorning, twoInTheMorning.plusMinutes(1)));
    }

    @Test
    void returnsEveryPeriodOfARangeInOrder() {
        assertEquals(List.of(NIGHT.slot().on(START, "Night"), MORNING.slot().on(START.plusDays(1), "Morning"), NIGHT.slot().on(START.plusDays(3), "Night")),
                WARD.periodsBetween(START.atStartOfDay(), START.plusDays(4).atStartOfDay()));
    }

    @Test
    void leavesOutPeriodsThatOnlyTouchTheRange() {
        assertEquals(List.of(), WARD.periodsBetween(START.plusDays(1).atTime(15, 0), START.plusDays(3).atTime(22, 0)));
    }

    @Test
    void rejectsARangeThatEndsBeforeItStarts() {
        assertThrows(IllegalArgumentException.class, () -> WARD.periodsBetween(START.atTime(8, 0), START.atTime(7, 0)));
    }

    @Test
    void rejectsAMissingRange() {
        assertThrows(IllegalArgumentException.class, () -> WARD.periodsBetween(null, START.atTime(7, 0)));
    }
}
