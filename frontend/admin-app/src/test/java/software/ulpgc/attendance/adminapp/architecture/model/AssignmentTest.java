package software.ulpgc.attendance.adminapp.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssignmentTest {
    private static final LocalDate START = LocalDate.of(2026, 7, 1);

    @Test
    void openAssignmentNeverEnds() {
        Assignment assignment = new Assignment(new Assignee.Department("Oficina"), "s1", START, Optional.empty());
        assertFalse(assignment.isActiveOn(START.minusDays(1)));
        assertTrue(assignment.isActiveOn(START.plusYears(5)));
    }

    @Test
    void lastDayIsIncluded() {
        Assignment assignment = new Assignment(new Assignee.Person("0101"), "s1", START, Optional.of(START.plusDays(30)));
        assertTrue(assignment.isActiveOn(START.plusDays(30)));
        assertFalse(assignment.isActiveOn(START.plusDays(31)));
    }

    @Test
    void assigneeIncludesThePersonOrTheWholeDepartment() {
        assertTrue(new Assignee.Person("0101").includes(FakeBackend.ANA));
        assertTrue(new Assignee.Department("oficina").includes(FakeBackend.ANA));
        assertFalse(new Assignee.Department("Planta").includes(FakeBackend.ANA));
    }
}
