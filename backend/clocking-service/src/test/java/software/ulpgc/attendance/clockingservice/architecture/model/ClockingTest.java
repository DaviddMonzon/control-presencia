package software.ulpgc.attendance.clockingservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class ClockingTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private static final LocalDateTime MONDAY_15 = LocalDateTime.of(2026, 1, 5, 15, 0);
    private static final LocalDateTime TUESDAY_8 = LocalDateTime.of(2026, 1, 6, 8, 0);

    private static Clocking clocking(LocalDateTime time, ClockingType type) {
        return new Clocking("E-001", time, type, TERMINAL);
    }

    @Test
    void needsAllItsFields() {
        assertThrows(IllegalArgumentException.class, () -> new Clocking(" ", MONDAY_8, IN, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking(null, MONDAY_8, IN, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking("E-001", null, IN, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking("E-001", MONDAY_8, null, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking("E-001", MONDAY_8, IN, null));
    }

    @Test
    void isOfItsEmployeeIgnoringCaseAndSpaces() {
        Clocking clocking = new Clocking(" E-001 ", MONDAY_8, IN, TERMINAL);
        assertTrue(clocking.isOf("e-001"));
        assertFalse(clocking.isOf("E-002"));
    }

    @Test
    void isBetweenIncludesTheStartButNotTheEnd() {
        assertTrue(clocking(MONDAY_8, IN).isBetween(MONDAY_8, MONDAY_15));
        assertFalse(clocking(MONDAY_15, OUT).isBetween(MONDAY_8, MONDAY_15));
    }

    @Test
    void firstClockingMustBeAnEntry() {
        assertTrue(clocking(MONDAY_8, IN).canFollow(Optional.empty()));
        assertFalse(clocking(MONDAY_8, OUT).canFollow(Optional.empty()));
    }

    @Test
    void exitCanFollowAnEntry() {
        assertTrue(clocking(MONDAY_15, OUT).canFollow(Optional.of(clocking(MONDAY_8, IN))));
    }

    @Test
    void entryCanFollowAnExit() {
        assertTrue(clocking(TUESDAY_8, IN).canFollow(Optional.of(clocking(MONDAY_15, OUT))));
    }

    @Test
    void exitCannotFollowAnExit() {
        assertFalse(clocking(MONDAY_15, OUT).canFollow(Optional.of(clocking(MONDAY_8, OUT))));
    }

    @Test
    void entryCannotFollowAnEntryOfTheSameDay() {
        assertFalse(clocking(MONDAY_15, IN).canFollow(Optional.of(clocking(MONDAY_8, IN))));
    }

    @Test
    void entryCanFollowAForgottenEntryOfAPreviousDay() {
        assertTrue(clocking(TUESDAY_8, IN).canFollow(Optional.of(clocking(MONDAY_8, IN))));
    }

    @Test
    void cannotFollowAClockingAtTheSameTimeOrLater() {
        assertFalse(clocking(MONDAY_8, OUT).canFollow(Optional.of(clocking(MONDAY_8, IN))));
        assertFalse(clocking(MONDAY_8, OUT).canFollow(Optional.of(clocking(MONDAY_15, IN))));
    }

    @Test
    void nightShiftExitCanFollowTheEntryOfThePreviousDay() {
        LocalDateTime monday22 = LocalDateTime.of(2026, 1, 5, 22, 0);
        LocalDateTime tuesday6 = LocalDateTime.of(2026, 1, 6, 6, 0);
        assertTrue(clocking(tuesday6, OUT).canFollow(Optional.of(clocking(monday22, IN))));
    }
}
