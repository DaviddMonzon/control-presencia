package software.ulpgc.attendance.clockingservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class SealTest {
    private final Clocking entry = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL);

    @Test
    void initialSealIsMadeOfZeros() {
        assertEquals("0".repeat(64), Seal.initial().hash());
    }

    @Test
    void nextSealIsTheSha256OfThePreviousSealAndTheClockingWithSeconds() {
        assertEquals(new Seal("ca79209bf4941ffc7e5ce85190934f76924f849291fea84a052d647891cbeed4"), Seal.initial().next("c-1", entry));
    }

    @Test
    void sameClockingAfterTheSameSealGivesTheSameSeal() {
        assertEquals(Seal.initial().next("c-1", entry), Seal.initial().next("c-1", entry));
    }

    @Test
    void anyChangeGivesAnotherSeal() {
        Seal seal = Seal.initial().next("c-1", entry);
        assertNotEquals(seal, Seal.initial().next("c-2", entry));
        assertNotEquals(seal, Seal.initial().next("c-1", Clocking.in("E-002", entry.time(), TERMINAL)));
        assertNotEquals(seal, Seal.initial().next("c-1", Clocking.in("E-001", entry.time().plusSeconds(1), TERMINAL)));
        assertNotEquals(seal, Seal.initial().next("c-1", Clocking.out("E-001", entry.time(), TERMINAL)));
        assertNotEquals(seal, Seal.initial().next("c-1", Clocking.in("E-001", entry.time(), MOBILE)));
        assertNotEquals(seal, seal.next("c-1", entry));
    }

    @Test
    void rejectsAnythingThatIsNotALowercaseSha256() {
        assertThrows(IllegalArgumentException.class, () -> new Seal(null));
        assertThrows(IllegalArgumentException.class, () -> new Seal("0".repeat(63)));
        assertThrows(IllegalArgumentException.class, () -> new Seal("0".repeat(65)));
        assertThrows(IllegalArgumentException.class, () -> new Seal("A".repeat(64)));
        assertThrows(IllegalArgumentException.class, () -> new Seal("g".repeat(64)));
    }
}
