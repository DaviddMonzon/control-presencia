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
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class RegisterClockingUseCaseTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private static final LocalDateTime MONDAY_15 = LocalDateTime.of(2026, 1, 5, 15, 0);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 5, 16, 0);
    private final Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RegisterClockingUseCase useCase = new RegisterClockingUseCase(store, new FakeEmployeeGateway(), clock);

    @Test
    void storesTheClockingUnderANewId() {
        Clocking entry = new Clocking("E-001", MONDAY_8, IN, TERMINAL);
        String id = useCase.execute(entry);
        assertEquals(Optional.of(entry), store.load(id));
    }

    @Test
    void registersAnEntryAndThenAnExit() {
        String entry = useCase.execute(new Clocking("E-001", MONDAY_8, IN, TERMINAL));
        String exit = useCase.execute(new Clocking("E-001", MONDAY_15, OUT, TERMINAL));
        assertEquals(List.of(entry, exit), List.copyOf(store.all().keySet()));
    }

    @Test
    void unknownEmployeeIsNotFoundAndNothingIsStored() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(new Clocking("E-999", MONDAY_8, IN, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void employeeWhoLeftCannotClockAndNothingIsStored() {
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(new Clocking("E-003", MONDAY_8, IN, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void employeeCannotClockBeforeBeingHired() {
        Clocking beforeHiring = new Clocking("E-001", LocalDateTime.of(2024, 12, 31, 8, 0), IN, TERMINAL);
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(beforeHiring));
    }

    @Test
    void clockingInTheFutureIsRejectedAndNothingIsStored() {
        assertThrows(FutureClockingException.class, () -> useCase.execute(new Clocking("E-001", NOW.plusMinutes(6), IN, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void toleratesATerminalClockSlightlyAhead() {
        assertDoesNotThrow(() -> useCase.execute(new Clocking("E-001", NOW.plusMinutes(5), IN, TERMINAL)));
    }

    @Test
    void unavailableEmployeeServiceStoresNothing() {
        EmployeeGateway unavailable = code -> {
            throw new UncheckedIOException(new IOException("Employee service unavailable"));
        };
        RegisterClockingUseCase withoutEmployees = new RegisterClockingUseCase(store, unavailable, clock);
        assertThrows(UncheckedIOException.class, () -> withoutEmployees.execute(new Clocking("E-001", MONDAY_8, IN, TERMINAL)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void duplicatedClockingIsRejectedAndNothingIsStored() {
        useCase.execute(new Clocking("E-001", MONDAY_8, IN, TERMINAL));
        assertThrows(IncoherentClockingException.class, () -> useCase.execute(new Clocking("E-001", MONDAY_8, IN, TERMINAL)));
        assertEquals(1, store.all().size());
    }

    @Test
    void exitWithoutEntryIsRejected() {
        assertThrows(IncoherentClockingException.class, () -> useCase.execute(new Clocking("E-001", MONDAY_15, OUT, TERMINAL)));
    }

    @Test
    void comparesOnlyWithTheLastClockingOfTheSameEmployee() {
        useCase.execute(new Clocking("E-001", MONDAY_8, IN, TERMINAL));
        assertDoesNotThrow(() -> useCase.execute(new Clocking("e-002", MONDAY_8, IN, TERMINAL)));
        assertDoesNotThrow(() -> useCase.execute(new Clocking("e-001", MONDAY_15, OUT, TERMINAL)));
    }
}
