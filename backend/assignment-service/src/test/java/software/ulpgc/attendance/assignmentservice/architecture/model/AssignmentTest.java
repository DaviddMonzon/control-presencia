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
    void isForItsAssigneeIgnoringCase() {
        assertTrue(assignment(JANUARY_1, null).isFor(new Employee("e-001")));
        assertFalse(assignment(JANUARY_1, null).isFor(new Employee("E-002")));
    }

    @Test
    void canBeGivenToAnotherAssigneeKeepingItsPeriod() {
        Assignment assignment = new Assignment(new Employee("e-001"), "office", LocalDate.of(2026, 1, 1), Optional.of(LocalDate.of(2026, 1, 31)));
        assertEquals(new Assignment(new Employee("E-001"), "office", LocalDate.of(2026, 1, 1), Optional.of(LocalDate.of(2026, 1, 31))),
                assignment.to(new Employee("E-001")));
    }
}
