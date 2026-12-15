package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CycleTest {
    private static final LocalDate DECEMBER_1 = LocalDate.of(2026, 12, 1);
    private final Cycle eightDays = new Cycle(DECEMBER_1, 8);
    private final Cycle fourDays = new Cycle(DECEMBER_1, 4);

    @Test
    void theStartIsDayZero() {
        assertEquals(0, eightDays.dayOf(DECEMBER_1));
    }

    @Test
    void countsDaysFromTheStart() {
        assertEquals(6, eightDays.dayOf(LocalDate.of(2026, 12, 7)));
    }

    @Test
    void wrapsAroundAfterTheLastDay() {
        assertEquals(0, eightDays.dayOf(LocalDate.of(2026, 12, 9)));
    }

    @Test
    void datesBeforeTheStartStayInsideTheCycle() {
        assertEquals(7, eightDays.dayOf(LocalDate.of(2026, 11, 30)));
    }

    @Test
    void startsAgainEveryFourDays() {
        assertTrue(fourDays.startsOn(LocalDate.of(2026, 12, 5)));
    }

    @Test
    void doesNotStartOnOtherDays() {
        assertFalse(fourDays.startsOn(LocalDate.of(2026, 12, 6)));
    }

    @Test
    void rejectsAZeroLength() {
        assertThrows(IllegalArgumentException.class, () -> new Cycle(DECEMBER_1, 0));
    }

    @Test
    void rejectsANegativeLength() {
        assertThrows(IllegalArgumentException.class, () -> new Cycle(DECEMBER_1, -1));
    }

    @Test
    void rejectsAMissingStart() {
        assertThrows(IllegalArgumentException.class, () -> new Cycle(null, 4));
    }
}
