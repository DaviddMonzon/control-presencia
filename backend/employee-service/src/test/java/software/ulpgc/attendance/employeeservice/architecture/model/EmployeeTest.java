package software.ulpgc.attendance.employeeservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeTest {
    private static final LocalDate HIRED_ON = LocalDate.of(2024, 3, 1);
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, Optional.empty());

    @Test
    void acceptsLettersDigitsAndInnerDashesInTheCode() {
        assertDoesNotThrow(() -> employeeCoded("E-001"));
        assertDoesNotThrow(() -> employeeCoded("7"));
        assertDoesNotThrow(() -> employeeCoded("a".repeat(20)));
    }

    @Test
    void rejectsInvalidCodes() {
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("-E001"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("E 001"));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded("a".repeat(21)));
        assertThrows(IllegalArgumentException.class, () -> employeeCoded(null));
    }

    @Test
    void rejectsBlankNamesAndDepartment() {
        assertThrows(IllegalArgumentException.class, () -> new Employee("E-001", " ", "Pérez", "Kitchen", HIRED_ON, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employee("E-001", "Ana", null, "Kitchen", HIRED_ON, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employee("E-001", "Ana", "Pérez", "", HIRED_ON, Optional.empty()));
    }

    @Test
    void rejectsMissingDates() {
        assertThrows(IllegalArgumentException.class, () -> new Employee("E-001", "Ana", "Pérez", "Kitchen", null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, null));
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
        Employee terminated = ana.terminatedOn(LocalDate.of(2026, 12, 31));
        assertEquals(ana, new Employee(terminated.code(), terminated.firstName(), terminated.lastName(), terminated.department(), terminated.hiredOn(), Optional.empty()));
    }

    @Test
    void cannotBeTerminatedTwice() {
        Employee terminated = ana.terminatedOn(LocalDate.of(2026, 12, 31));
        assertThrows(IllegalStateException.class, () -> terminated.terminatedOn(LocalDate.of(2027, 1, 31)));
    }

    @Test
    void rejectsAMissingTerminationDate() {
        assertThrows(IllegalArgumentException.class, () -> ana.terminatedOn(null));
    }

    private static Employee employeeCoded(String code) {
        return new Employee(code, "Ana", "Pérez", "Kitchen", HIRED_ON, Optional.empty());
    }
}
