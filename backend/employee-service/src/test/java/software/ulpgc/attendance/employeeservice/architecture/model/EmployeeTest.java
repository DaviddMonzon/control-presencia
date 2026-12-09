package software.ulpgc.attendance.employeeservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeTest {
    private static final LocalDate HIRED_ON = LocalDate.of(2024, 3, 1);
    private static final LocalDate DECEMBER_31 = LocalDate.of(2026, 12, 31);
    private final Employee ana = employee("E-001", "Ana", "Pérez", "Kitchen");

    @Test
    void acceptsLettersDigitsAndInnerDashesInTheCode() {
        assertDoesNotThrow(() -> employeeCoded("E-001"));
        assertDoesNotThrow(() -> employeeCoded("7"));
        assertDoesNotThrow(() -> employeeCoded("a".repeat(20)));
    }

    @Test
    void rejectsInvalidCodes() {
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("-E001"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("E001-"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("E 001"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("Ñ-1"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded(""));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("a".repeat(21)));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded(null));
    }

    @Test
    void rejectsMissingOrBlankNames() {
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", null, "Pérez", "Kitchen"));
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", " ", "Pérez", "Kitchen"));
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", "Ana", null, "Kitchen"));
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", "Ana", " ", "Kitchen"));
    }

    @Test
    void rejectsMissingOrBlankDepartment() {
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", "Ana", "Pérez", null));
        assertThrows(IllegalArgumentException.class, () -> employee("E-001", "Ana", "Pérez", ""));
    }

    @Test
    void stripsSurroundingSpacesFromNamesAndDepartment() {
        assertEquals(ana, employee("E-001", " Ana ", "Pérez  ", "  Kitchen"));
    }

    @Test
    void rejectsMissingDates() {
        assertThrows(IllegalArgumentException.class,
                () -> new Employee("E-001", "Ana", "Pérez", "Kitchen", null, Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, null));
    }

    @Test
    void rejectsLeavingBeforeBeingHired() {
        assertThrows(IllegalArgumentException.class, () -> ana.terminatedOn(HIRED_ON.minusDays(1)));
    }

    @Test
    void canLeaveTheSameDayItWasHired() {
        assertEquals(Optional.of(HIRED_ON), ana.terminatedOn(HIRED_ON).leftOn());
    }

    @Test
    void terminationKeepsTheRestOfTheData() {
        Employee expected = new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, Optional.of(DECEMBER_31));
        assertEquals(expected, ana.terminatedOn(DECEMBER_31));
    }

    @Test
    void cannotBeTerminatedTwice() {
        Employee terminated = ana.terminatedOn(DECEMBER_31);
        assertThrows(EmploymentAlreadyTerminatedException.class, () -> terminated.terminatedOn(DECEMBER_31));
    }

    @Test
    void rejectsAMissingTerminationDate() {
        assertThrows(IllegalArgumentException.class, () -> ana.terminatedOn(null));
    }

    private static Employee employeeCoded(String code) {
        return employee(code, "Ana", "Pérez", "Kitchen");
    }

    private static Employee employee(String code, String firstName, String lastName, String department) {
        return new Employee(code, firstName, lastName, department, HIRED_ON, Optional.empty());
    }
}
