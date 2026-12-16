package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class RegisterClockingUseCaseTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private static final LocalDateTime MONDAY_15 = LocalDateTime.of(2026, 1, 5, 15, 0);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 5, 16, 0);
    private final Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RegisterClockingUseCase useCase = new RegisterClockingUseCase(store, new FakeEmployeeGateway(), clock);

    @Test
    void storesTheClockingUnderANewId() {
        Clocking entry = Clocking.in("E-001", MONDAY_8, TERMINAL);
        String id = useCase.execute(entry);
        assertEquals(Optional.of(entry), store.load(id));
    }

    @Test
    void registersAnEntryAndThenAnExit() {
        String entry = useCase.execute(Clocking.in("E-001", MONDAY_8, TERMINAL));
        String exit = useCase.execute(Clocking.out("E-001", MONDAY_15, TERMINAL));
        assertEquals(List.of(entry, exit), List.copyOf(store.all().keySet()));
    }

    @Test
    void unknownEmployeeIsNotFoundAndNothingIsStored() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(Clocking.in("E-999", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void employeeWhoLeftCannotClockAndNothingIsStored() {
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(Clocking.in("E-003", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void employeeCannotClockBeforeBeingHired() {
        Clocking beforeHiring = Clocking.in("E-001", LocalDateTime.of(2024, 12, 31, 8, 0), TERMINAL);
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(beforeHiring));
    }

    @Test
    void clockingInTheFutureIsRejectedAndNothingIsStored() {
        assertThrows(FutureClockingException.class, () -> useCase.execute(Clocking.in("E-001", NOW.plusMinutes(6), TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void toleratesATerminalClockSlightlyAhead() {
        assertDoesNotThrow(() -> useCase.execute(Clocking.in("E-001", NOW.plusMinutes(5), TERMINAL)));
    }

    @Test
    void unavailableEmployeeServiceStoresNothing() {
        EmployeeGateway unavailable = code -> {
            throw new UncheckedIOException(new IOException("Employee service unavailable"));
        };
        RegisterClockingUseCase withoutEmployees = new RegisterClockingUseCase(store, unavailable, clock);
        assertThrows(UncheckedIOException.class, () -> withoutEmployees.execute(Clocking.in("E-001", MONDAY_8, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void duplicatedClockingIsRejectedAndNothingIsStored() {
        useCase.execute(Clocking.in("E-001", MONDAY_8, TERMINAL));
        assertThrows(IncoherentClockingException.class, () -> useCase.execute(Clocking.in("E-001", MONDAY_8, TERMINAL)));
        assertEquals(1, store.all().size());
    }

    @Test
    void exitWithoutEntryIsRejected() {
        assertThrows(IncoherentClockingException.class, () -> useCase.execute(Clocking.out("E-001", MONDAY_15, TERMINAL)));
    }

    @Test
    void comparesOnlyWithTheLastClockingOfTheSameEmployee() {
        useCase.execute(Clocking.in("E-001", MONDAY_8, TERMINAL));
        assertDoesNotThrow(() -> useCase.execute(Clocking.in("e-002", MONDAY_8, TERMINAL)));
        assertDoesNotThrow(() -> useCase.execute(Clocking.out("e-001", MONDAY_15, TERMINAL)));
    }
}
