package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.*;
import static java.time.Duration.ofHours;
import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.scheduleservice.architecture.model.Schedules.*;

class SchedulesTest {
    private static final LocalDate FIRST_MONDAY = LocalDate.of(2026, 1, 5);

    private static TimeSlot slot(int hour, int hours) {
        return new TimeSlot(LocalTime.of(hour, 0), ofHours(hours));
    }

    @Test
    void buildsAContinuousSchedule() {
        assertEquals(new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), slot(8, 7)),
                continuous("Office").between(MONDAY, FRIDAY).at(8, 0).lasting(ofHours(7)));
    }

    @Test
    void buildsASplitSchedule() {
        assertEquals(new SplitSchedule("Restaurant", EnumSet.range(TUESDAY, SUNDAY), slot(12, 4), slot(20, 4)),
                split("Restaurant").between(TUESDAY, SUNDAY).at(12, 0).lasting(ofHours(4)).andAt(20, 0).lasting(ofHours(4)));
    }

    @Test
    void buildsARotatingSchedule() {
        assertEquals(new RotatingSchedule("Ward", FIRST_MONDAY, List.of(Optional.of(new Shift("Morning", slot(7, 8))), Optional.empty())),
                rotating("Ward").from(FIRST_MONDAY).shift("Morning").at(7, 0).lasting(ofHours(8)).dayOff().repeat());
    }

    @Test
    void buildsAnOnCallSchedule() {
        assertEquals(new OnCallSchedule("Emergency", new Cycle(FIRST_MONDAY, 4), slot(8, 24)),
                onCall("Emergency").from(FIRST_MONDAY).every(4).at(8, 0).lasting(ofHours(24)));
    }

    @Test
    void theSchedulesKeepTheirOwnValidation() {
        assertThrows(IllegalArgumentException.class, () -> continuous(" ").on(MONDAY).at(8, 0).lasting(ofHours(7)));
        assertThrows(IllegalArgumentException.class, () -> split("Shop").on(MONDAY).at(9, 0).lasting(ofHours(5)).andAt(13, 0).lasting(ofHours(4)));
        assertThrows(IllegalArgumentException.class, () -> onCall("Emergency").from(FIRST_MONDAY).every(0).at(8, 0).lasting(ofHours(24)));
    }
}
