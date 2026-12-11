package software.ulpgc.attendance.assignmentservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest {
    private static final Employee ANA = new Employee("E-001");
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate JANUARY_31 = LocalDate.of(2026, 1, 31);

    private static Assignment assignment(LocalDate start, LocalDate end) {
        return new Assignment(ANA, "office", start, Optional.ofNullable(end));
    }

    @Test
    void needsAllItsFields() {
        assertThrows(IllegalArgumentException.class, () -> new Assignment(null, "office", JANUARY_1, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Assignment(ANA, " ", JANUARY_1, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Assignment(ANA, "office", null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Assignment(ANA, "office", JANUARY_1, null));
    }

    @Test
    void cannotEndBeforeItStarts() {
        assertThrows(IllegalArgumentException.class, () -> assignment(JANUARY_31, JANUARY_1));
    }

    @Test
    void canLastASingleDay() {
        assertTrue(assignment(JANUARY_1, JANUARY_1).covers(JANUARY_1));
    }

    @Test
    void coversItsFirstAndLastDays() {
        Assignment january = assignment(JANUARY_1, JANUARY_31);
        assertTrue(january.covers(JANUARY_1));
        assertTrue(january.covers(JANUARY_31));
    }

    @Test
    void doesNotCoverDaysOutsideItsPeriod() {
        Assignment january = assignment(JANUARY_1, JANUARY_31);
        assertFalse(january.covers(JANUARY_1.minusDays(1)));
        assertFalse(january.covers(JANUARY_31.plusDays(1)));
    }

    @Test
    void openEndedCoversAnyLaterDay() {
        assertTrue(assignment(JANUARY_1, null).covers(LocalDate.of(2099, 12, 31)));
    }

    @Test
    void closingEndsItTheDayBefore() {
        assertEquals(assignment(JANUARY_1, JANUARY_31), assignment(JANUARY_1, null).closedBefore(JANUARY_31.plusDays(1)));
    }

    @Test
    void closingShortensALaterEnd() {
        Assignment firstHalf = assignment(JANUARY_1, LocalDate.of(2026, 6, 30));
        assertEquals(assignment(JANUARY_1, JANUARY_31), firstHalf.closedBefore(JANUARY_31.plusDays(1)));
    }

    @Test
    void closingKeepsAnAssignmentThatHasAlreadyEnded() {
        Assignment january = assignment(JANUARY_1, JANUARY_31);
        assertEquals(january, january.closedBefore(LocalDate.of(2026, 3, 1)));
        assertEquals(january, january.closedBefore(JANUARY_31.plusDays(1)));
    }

    @Test
    void cannotBeClosedOnOrBeforeItsStart() {
        Assignment january = assignment(JANUARY_1, null);
        assertThrows(OverlappingAssignmentException.class, () -> january.closedBefore(JANUARY_1));
        assertThrows(OverlappingAssignmentException.class, () -> january.closedBefore(JANUARY_1.minusDays(1)));
    }
}
