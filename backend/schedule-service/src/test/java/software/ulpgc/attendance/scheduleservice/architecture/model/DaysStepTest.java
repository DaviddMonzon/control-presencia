package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.*;

class DaysStepTest {
    private final DaysStep<Set<DayOfWeek>> step = new DaysStep<>(days -> days);

    @Test
    void takesTheGivenDays() {
        assertEquals(EnumSet.of(MONDAY, WEDNESDAY), step.on(MONDAY, WEDNESDAY));
    }

    @Test
    void takesEveryDayBetweenTwoIncludingBoth() {
        assertEquals(EnumSet.range(MONDAY, FRIDAY), step.between(MONDAY, FRIDAY));
        assertEquals(EnumSet.allOf(DayOfWeek.class), step.between(MONDAY, SUNDAY));
    }

    @Test
    void aRangeCanCrossTheEndOfTheWeek() {
        assertEquals(EnumSet.of(FRIDAY, SATURDAY, SUNDAY, MONDAY), step.between(FRIDAY, MONDAY));
    }

    @Test
    void aRangeOfOneDayHasOnlyThatDay() {
        assertEquals(EnumSet.of(SUNDAY), step.between(SUNDAY, SUNDAY));
    }

    @Test
    void repeatedDaysAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> step.on(MONDAY, MONDAY));
    }
}
