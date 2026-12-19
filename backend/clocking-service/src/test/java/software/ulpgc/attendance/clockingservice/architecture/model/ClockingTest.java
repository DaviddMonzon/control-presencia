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
        assertThrows(IllegalArgumentException.class, () -> Clocking.in(" ", MONDAY_8, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking(null, MONDAY_8, IN, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> Clocking.in("E-001", null, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking("E-001", MONDAY_8, null, TERMINAL));
        assertThrows(IllegalArgumentException.class, () -> new Clocking("E-001", MONDAY_8, IN, null));
    }

    @Test
    void isOfItsEmployeeIgnoringCaseAndSpaces() {
        Clocking clocking = Clocking.in(" E-001 ", MONDAY_8, TERMINAL);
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
    void sameTypeCannotRepeatWithinTwelveHours() {
        assertFalse(clocking(MONDAY_15, IN).canFollow(Optional.of(clocking(MONDAY_8, IN))));
        assertFalse(clocking(MONDAY_15, OUT).canFollow(Optional.of(clocking(MONDAY_8, OUT))));
    }

    @Test
    void entryJustAfterMidnightIsStillARepetition() {
        LocalDateTime sunday2359 = LocalDateTime.of(2026, 1, 4, 23, 59);
        assertFalse(clocking(MONDAY_8.withHour(0).withMinute(1), IN).canFollow(Optional.of(clocking(sunday2359, IN))));
    }

    @Test
    void entryCanFollowAForgottenExitAfterTwelveHours() {
        assertTrue(clocking(TUESDAY_8, IN).canFollow(Optional.of(clocking(MONDAY_8, IN))));
        assertTrue(clocking(MONDAY_8.plusHours(12), IN).canFollow(Optional.of(clocking(MONDAY_8, IN))));
    }

    @Test
    void exitCanFollowAForgottenEntryAfterTwelveHours() {
        assertTrue(clocking(MONDAY_15.plusDays(1), OUT).canFollow(Optional.of(clocking(MONDAY_15, OUT))));
    }

    @Test
    void mistakenEntryDuringANightShiftIsRejected() {
        LocalDateTime monday22 = LocalDateTime.of(2026, 1, 5, 22, 0);
        assertFalse(clocking(LocalDateTime.of(2026, 1, 6, 6, 0), IN).canFollow(Optional.of(clocking(monday22, IN))));
    }

    @Test
    void keepsTheTimeInWholeSeconds() {
        assertEquals(MONDAY_8.withSecond(5), clocking(MONDAY_8.withSecond(5).withNano(500_000_000), IN).time());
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

    @Test
    void factoriesCreateEntriesAndExits() {
        assertEquals(new Clocking("E-001", MONDAY_8, IN, TERMINAL), Clocking.in("E-001", MONDAY_8, TERMINAL));
        assertEquals(new Clocking("E-001", MONDAY_15, OUT, TERMINAL), Clocking.out("E-001", MONDAY_15, TERMINAL));
    }

    @Test
    void lateEntryFitsBetweenTheExitOfTheDayBeforeAndTheExitOfItsDay() {
        Clocking lateEntry = clocking(TUESDAY_8, IN);
        assertTrue(lateEntry.fitsBetween(Optional.of(clocking(MONDAY_15, OUT)), Optional.of(clocking(TUESDAY_8.withHour(15), OUT))));
    }

    @Test
    void clockingDoesNotFitWhenTheNextOneCannotFollowIt() {
        Clocking lateEntry = clocking(MONDAY_8, IN);
        assertFalse(lateEntry.fitsBetween(Optional.empty(), Optional.of(clocking(MONDAY_15, IN))));
        assertFalse(lateEntry.fitsBetween(Optional.empty(), Optional.of(clocking(MONDAY_8, OUT))));
    }

    @Test
    void clockingDoesNotFitWhenItCannotFollowThePreviousOne() {
        assertFalse(clocking(MONDAY_15, IN).fitsBetween(Optional.of(clocking(MONDAY_8, IN)), Optional.empty()));
    }

    @Test
    void firstEntryFitsWithoutNeighbours() {
        assertTrue(clocking(MONDAY_8, IN).fitsBetween(Optional.empty(), Optional.empty()));
        assertFalse(clocking(MONDAY_8, OUT).fitsBetween(Optional.empty(), Optional.empty()));
    }

    @Test
    void canBeRewrittenWithTheCodeOfItsEmployee() {
        assertEquals(Clocking.in("E-001", MONDAY_8, TERMINAL), Clocking.in("e-001", MONDAY_8, TERMINAL).by("E-001"));
    }
}
