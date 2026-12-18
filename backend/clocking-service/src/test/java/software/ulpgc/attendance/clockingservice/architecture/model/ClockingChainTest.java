package software.ulpgc.attendance.clockingservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class ClockingChainTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private final SealedClocking first = SealedClocking.of("c-1", Clocking.in("E-001", MONDAY_8, TERMINAL), Seal.initial());
    private final SealedClocking second = SealedClocking.of("c-2", Clocking.out("E-001", MONDAY_8.plusHours(7), TERMINAL), first.seal());
    private final SealedClocking third = SealedClocking.of("c-3", Clocking.in("E-001", MONDAY_8.plusDays(1), TERMINAL), second.seal());

    @Test
    void emptyChainIsIntact() {
        ClockingChain chain = new ClockingChain(List.of());
        assertTrue(chain.isIntact());
        assertEquals(0, chain.size());
        assertEquals(Seal.initial(), chain.head());
    }

    @Test
    void chainOfLinkedClockingsIsIntact() {
        ClockingChain chain = new ClockingChain(List.of(first, second, third));
        assertTrue(chain.isIntact());
        assertEquals(Optional.empty(), chain.firstBrokenLink());
        assertEquals(3, chain.size());
        assertEquals(third.seal(), chain.head());
    }

    @Test
    void changedClockingIsTheFirstBrokenLink() {
        SealedClocking changed = new SealedClocking("c-2", Clocking.out("E-001", MONDAY_8.plusHours(9), TERMINAL), first.seal(), second.seal());
        assertEquals(Optional.of(changed), new ClockingChain(List.of(first, changed, third)).firstBrokenLink());
    }

    @Test
    void resealedClockingBreaksTheNextLink() {
        SealedClocking resealed = SealedClocking.of("c-2", Clocking.out("E-001", MONDAY_8.plusHours(9), TERMINAL), first.seal());
        assertEquals(Optional.of(third), new ClockingChain(List.of(first, resealed, third)).firstBrokenLink());
    }

    @Test
    void deletedClockingBreaksTheNextLink() {
        assertEquals(Optional.of(third), new ClockingChain(List.of(first, third)).firstBrokenLink());
        assertEquals(Optional.of(second), new ClockingChain(List.of(second, third)).firstBrokenLink());
    }

    @Test
    void deletingTheLastClockingsIsNotDetected() {
        assertTrue(new ClockingChain(List.of(first, second)).isIntact());
    }

    @Test
    void cannotBeChangedFromOutside() {
        List<SealedClocking> links = new ArrayList<>(List.of(first));
        ClockingChain chain = new ClockingChain(links);
        links.add(third);
        assertEquals(1, chain.size());
        assertThrows(UnsupportedOperationException.class, () -> chain.links().add(third));
        assertThrows(IllegalArgumentException.class, () -> new ClockingChain(null));
    }
}
