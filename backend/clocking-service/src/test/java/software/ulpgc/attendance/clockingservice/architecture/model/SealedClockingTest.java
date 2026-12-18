package software.ulpgc.attendance.clockingservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class SealedClockingTest {
    private final Clocking entry = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL);

    @Test
    void isSealedAfterThePreviousSeal() {
        SealedClocking sealed = SealedClocking.of("c-1", entry, Seal.initial());
        assertEquals(Seal.initial(), sealed.previous());
        assertEquals(Seal.initial().next("c-1", entry), sealed.seal());
        assertTrue(sealed.isIntact());
    }

    @Test
    void isNotIntactWhenItsDataChangesAfterBeingSealed() {
        Seal seal = SealedClocking.of("c-1", entry, Seal.initial()).seal();
        Clocking changed = Clocking.in("E-001", entry.time().minusHours(1), TERMINAL);
        assertFalse(new SealedClocking("c-1", changed, Seal.initial(), seal).isIntact());
        assertFalse(new SealedClocking("c-2", entry, Seal.initial(), seal).isIntact());
    }

    @Test
    void isNotIntactWhenItsPreviousSealChanges() {
        SealedClocking sealed = SealedClocking.of("c-1", entry, Seal.initial());
        assertFalse(new SealedClocking("c-1", entry, sealed.seal(), sealed.seal()).isIntact());
    }

    @Test
    void requiresAllItsParts() {
        Seal seal = Seal.initial();
        assertThrows(IllegalArgumentException.class, () -> new SealedClocking(null, entry, seal, seal));
        assertThrows(IllegalArgumentException.class, () -> new SealedClocking(" ", entry, seal, seal));
        assertThrows(IllegalArgumentException.class, () -> new SealedClocking("c-1", null, seal, seal));
        assertThrows(IllegalArgumentException.class, () -> new SealedClocking("c-1", entry, null, seal));
        assertThrows(IllegalArgumentException.class, () -> new SealedClocking("c-1", entry, seal, null));
    }
}
