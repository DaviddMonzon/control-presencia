package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SplitScheduleTest {
    private static final LocalDate A_MONDAY = LocalDate.of(2026, 12, 7);
    private static final LocalDate TUESDAY_8TH = LocalDate.of(2026, 12, 8);
    private static final Set<DayOfWeek> OPEN_DAYS = Set.of(TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY);
    private static final TimeSlot MORNING = TimeSlot.at(10, 0).lasting(Duration.ofHours(4));
    private static final TimeSlot AFTERNOON = TimeSlot.at(18, 0).lasting(Duration.ofHours(4));
    private final Schedule restaurant = new SplitSchedule("Restaurant", OPEN_DAYS, MORNING, AFTERNOON);

    @Test
    void worksBothSlotsOnAWorkingDay() {
        assertEquals(List.of(MORNING.on(TUESDAY_8TH, "Morning"), AFTERNOON.on(TUESDAY_8TH, "Afternoon")), restaurant.periodsOn(TUESDAY_8TH));
    }

    @Test
    void hasNoPeriodsOnADayOff() {
        assertEquals(List.of(), restaurant.periodsOn(A_MONDAY));
    }

    @Test
    void acceptsAOneMinuteBreak() {
        TimeSlot untilTwo = new TimeSlot(LocalTime.of(10, 0), Duration.ofHours(4).minusMinutes(1));
        assertDoesNotThrow(() -> new SplitSchedule("Restaurant", OPEN_DAYS, untilTwo, TimeSlot.at(14, 0).lasting(Duration.ofHours(4))));
    }

    @Test
    void rejectsAnAfternoonStartingWhenTheMorningEnds() {
        TimeSlot fromTwo = TimeSlot.at(14, 0).lasting(Duration.ofHours(4));
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", OPEN_DAYS, MORNING, fromTwo));
    }

    @Test
    void rejectsOverlappingSlots() {
        TimeSlot fromNoon = TimeSlot.at(12, 0).lasting(Duration.ofHours(4));
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", OPEN_DAYS, MORNING, fromNoon));
    }

    @Test
    void explainsWhyTheSlotsOverlapInReadableTimes() {
        TimeSlot fromNoon = TimeSlot.at(12, 0).lasting(Duration.ofHours(4));
        assertEquals("No break between the morning ending at 14:00 and the afternoon starting at 12:00",
                assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", OPEN_DAYS, MORNING, fromNoon)).getMessage());
    }

    @Test
    void rejectsABlankName() {
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("", OPEN_DAYS, MORNING, AFTERNOON));
    }

    @Test
    void rejectsNoWorkingDays() {
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", Set.of(), MORNING, AFTERNOON));
    }

    @Test
    void rejectsAMissingMorning() {
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", OPEN_DAYS, null, AFTERNOON));
    }

    @Test
    void rejectsAMissingAfternoon() {
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule("Restaurant", OPEN_DAYS, MORNING, null));
    }
}
