package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RotatingScheduleTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final Shift MORNING = new Shift("Morning", new TimeSlot(LocalTime.of(7, 0), Duration.ofHours(8)));
    private static final Shift NIGHT = new Shift("Night", new TimeSlot(LocalTime.of(22, 0), Duration.ofHours(8)));
    private static final List<Optional<Shift>> ROTATION = List.of(Optional.of(MORNING), Optional.of(NIGHT), Optional.empty());

    private static RotatingSchedule ward() {
        return new RotatingSchedule("Ward", START, ROTATION);
    }

    @Test
    void worksTheFirstShiftOnTheStartDay() {
        assertEquals(List.of(MORNING.slot().on(START, "Morning")), ward().periodsOn(START));
    }

    @Test
    void worksTheNightShiftUntilTheNextMorning() {
        LocalDate day = START.plusDays(1);
        assertEquals(List.of(new ScheduledPeriod("Night", day.atTime(22, 0), day.plusDays(1).atTime(6, 0))), ward().periodsOn(day));
    }

    @Test
    void hasNoPeriodsOnARestDay() {
        assertEquals(List.of(), ward().periodsOn(START.plusDays(2)));
    }

    @Test
    void startsTheRotationAgainAfterItsLastDay() {
        LocalDate day = START.plusDays(3);
        assertEquals(List.of(MORNING.slot().on(day, "Morning")), ward().periodsOn(day));
    }

    @Test
    void followsTheRotationBeforeItsStart() {
        LocalDate day = START.minusDays(2);
        assertEquals(List.of(NIGHT.slot().on(day, "Night")), ward().periodsOn(day));
    }

    @Test
    void ignoresChangesToTheRotationAfterCreation() {
        List<Optional<Shift>> rotation = new ArrayList<>(ROTATION);
        RotatingSchedule schedule = new RotatingSchedule("Ward", START, rotation);
        rotation.set(0, Optional.empty());
        assertEquals(List.of(MORNING.slot().on(START, "Morning")), schedule.periodsOn(START));
    }

    @Test
    void rejectsABlankName() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingSchedule(" ", START, ROTATION));
    }

    @Test
    void rejectsAnEmptyRotation() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingSchedule("Ward", START, List.of()));
    }

    @Test
    void rejectsAMissingStart() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingSchedule("Ward", null, ROTATION));
    }

    @Test
    void rejectsAMissingRotation() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingSchedule("Ward", START, null));
    }

    @Test
    void rejectsARotationWithoutWorkingDays() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingSchedule("Ward", START, List.of(Optional.empty(), Optional.empty())));
    }
}
