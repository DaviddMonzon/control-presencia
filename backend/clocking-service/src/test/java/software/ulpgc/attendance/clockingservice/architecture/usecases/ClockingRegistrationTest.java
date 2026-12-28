package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class ClockingRegistrationTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private static final LocalDateTime MONDAY_15 = LocalDateTime.of(2026, 1, 5, 15, 0);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RecordingClockingPublisher publisher = new RecordingClockingPublisher();
    private final ClockingRegistration registration = new ClockingRegistration(store, new FakeEmployeeGateway(), publisher);

    @Test
    void storesTheClockingUnderANewId() {
        Clocking entry = Clocking.in("E-001", MONDAY_8, TERMINAL);
        String id = registration.register(entry);
        assertEquals(Optional.of(entry), store.load(id));
    }

    @Test
    void registersAnEntryAndThenAnExit() {
        String entry = registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        String exit = registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL));
        assertEquals(List.of(entry, exit), List.copyOf(store.all().keySet()));
    }

    @Test
    void unknownEmployeeIsNotFoundAndNothingIsStored() {
        assertThrows(EmployeeNotFoundException.class, () -> registration.register(Clocking.in("E-999", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void employeeWhoLeftCannotClockAndNothingIsStored() {
        assertThrows(InactiveEmployeeException.class, () -> registration.register(Clocking.in("E-003", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void nightShiftOfTheLastDayCanBeFinishedTheNextMorning() {
        LocalDateTime lastNight = LocalDateTime.of(2025, 12, 31, 22, 0);
        registration.register(Clocking.in("E-003", lastNight, TERMINAL));
        assertDoesNotThrow(() -> registration.register(Clocking.out("E-003", lastNight.plusHours(8), TERMINAL)));
        assertThrows(InactiveEmployeeException.class, () -> registration.register(Clocking.in("E-003", lastNight.plusHours(9), TERMINAL)));
    }

    @Test
    void employeeCannotClockBeforeBeingHired() {
        Clocking beforeHiring = Clocking.in("E-001", LocalDateTime.of(2024, 12, 31, 8, 0), TERMINAL);
        assertThrows(InactiveEmployeeException.class, () -> registration.register(beforeHiring));
    }

    @Test
    void unavailableEmployeeServiceStoresNothing() {
        EmployeeGateway unavailable = code -> {
            throw new UncheckedIOException(new IOException("Employee service unavailable"));
        };
        ClockingRegistration withoutEmployees = new ClockingRegistration(store, unavailable, publisher);
        assertThrows(UncheckedIOException.class, () -> withoutEmployees.register(Clocking.in("E-001", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void duplicatedClockingIsRejectedAndNothingIsStored() {
        registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL)));
        assertEquals(1, store.all().size());
    }

    @Test
    void exitWithoutEntryIsRejected() {
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL)));
    }

    @Test
    void comparesOnlyWithTheLastClockingOfTheSameEmployee() {
        registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        assertDoesNotThrow(() -> registration.register(Clocking.in("e-002", MONDAY_8, TERMINAL)));
        assertDoesNotThrow(() -> registration.register(Clocking.out("e-001", MONDAY_15, TERMINAL)));
    }

    @Test
    void publishesTheStoredClockingWithItsId() {
        Clocking entry = Clocking.in("E-001", MONDAY_8, TERMINAL);
        String id = registration.register(entry);
        assertEquals(Map.of(id, entry), publisher.published());
    }

    @Test
    void rejectedClockingIsNotPublished() {
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL)));
        assertThrows(EmployeeNotFoundException.class, () -> registration.register(Clocking.in("E-999", MONDAY_8, TERMINAL)));
        assertTrue(publisher.published().isEmpty());
    }

    @Test
    void sealsTheFirstClockingOfAnEmployeeAfterTheInitialSeal() {
        Clocking entry = Clocking.in("E-001", MONDAY_8, TERMINAL);
        String id = registration.register(entry);
        assertEquals(Optional.of(SealedClocking.of(id, entry, Seal.initial())), store.lastOf("E-001"));
    }

    @Test
    void chainsEachClockingToThePreviousOneOfTheSameEmployee() {
        registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        registration.register(Clocking.in("E-002", MONDAY_8, TERMINAL));
        registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL));
        assertTrue(store.chainOf("E-001").isIntact());
        assertEquals(2, store.chainOf("E-001").size());
        assertEquals(Seal.initial(), store.chainOf("E-002").links().getFirst().previous());
    }

    @Test
    void lateTerminalEntryIsAcceptedAndChainedAfterTheLastRegisteredClocking() {
        registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL));
        String webExit = registration.register(Clocking.out("E-001", MONDAY_15.plusDays(1), TERMINAL));
        String lateEntry = registration.register(Clocking.in("E-001", MONDAY_8.plusDays(1), TERMINAL));
        List<SealedClocking> links = store.chainOf("E-001").links();
        assertEquals(List.of(webExit, lateEntry), links.subList(2, 4).stream().map(SealedClocking::id).toList());
        assertTrue(store.chainOf("E-001").isIntact());
    }

    @Test
    void lateClockingThatBreaksTheOrderOfItsDayIsRejected() {
        registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL));
        registration.register(Clocking.out("E-001", MONDAY_15, TERMINAL));
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.in("E-001", MONDAY_8.plusHours(2), TERMINAL)));
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.out("E-001", MONDAY_8.plusHours(2), TERMINAL)));
        assertThrows(IncoherentClockingException.class, () -> registration.register(Clocking.in("E-001", MONDAY_8, TERMINAL)));
    }

    @Test
    void storesAndPublishesTheCodeAsTheEmployeeServiceWritesIt() {
        String id = registration.register(Clocking.in("e-001", MONDAY_8, TERMINAL));
        assertEquals(Optional.of(Clocking.in("E-001", MONDAY_8, TERMINAL)), store.load(id));
        assertEquals("E-001", publisher.published().get(id).employee());
    }
}
