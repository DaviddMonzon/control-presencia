package software.ulpgc.attendance.assignmentservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EmploymentTest {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private static final LocalDate LEFT = LocalDate.of(2025, 12, 31);

    @Test
    void needsAllItsFields() {
        assertThrows(IllegalArgumentException.class, () -> new Employment(" ", "Kitchen", HIRED, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", null, HIRED, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", "Kitchen", null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", "Kitchen", HIRED, null));
    }

    @Test
    void cannotEndBeforeItStarts() {
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", "Kitchen", LEFT, Optional.of(HIRED)));
    }

    @Test
    void coversFromTheHireDateUpToTheLeavingDate() {
        Employment employment = new Employment("E-001", "Kitchen", HIRED, Optional.of(LEFT));
        assertTrue(employment.covers(HIRED));
        assertTrue(employment.covers(LEFT));
        assertFalse(employment.covers(HIRED.minusDays(1)));
        assertFalse(employment.covers(LEFT.plusDays(1)));
    }

    @Test
    void currentEmploymentHasNoEnd() {
        assertTrue(new Employment("E-001", "Kitchen", HIRED, Optional.empty()).covers(LocalDate.of(2099, 12, 31)));
    }
}
