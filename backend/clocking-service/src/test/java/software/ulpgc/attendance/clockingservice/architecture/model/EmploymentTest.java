package software.ulpgc.attendance.clockingservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EmploymentTest {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private static final LocalDate LEFT = LocalDate.of(2025, 12, 31);

    @Test
    void needsTheEmployeeAHireDateAndAnOptionalLeavingDate() {
        assertThrows(IllegalArgumentException.class, () -> new Employment(" ", HIRED, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", HIRED, null));
    }

    @Test
    void cannotEndBeforeItStarts() {
        assertThrows(IllegalArgumentException.class, () -> new Employment("E-001", LEFT, Optional.of(HIRED)));
    }

    @Test
    void coversItsFirstAndLastDays() {
        Employment employment = new Employment("E-001", HIRED, Optional.of(LEFT));
        assertTrue(employment.covers(HIRED));
        assertTrue(employment.covers(LEFT));
    }

    @Test
    void doesNotCoverDaysBeforeHiringOrAfterLeaving() {
        Employment employment = new Employment("E-001", HIRED, Optional.of(LEFT));
        assertFalse(employment.covers(HIRED.minusDays(1)));
        assertFalse(employment.covers(LEFT.plusDays(1)));
    }

    @Test
    void currentEmploymentCoversAnyLaterDay() {
        assertTrue(new Employment("E-001", HIRED, Optional.empty()).covers(LocalDate.of(2099, 12, 31)));
    }
}
