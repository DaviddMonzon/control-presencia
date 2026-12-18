package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.WEB;

class RegisterOfflineClockingUseCaseTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 5, 16, 0);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RegisterOfflineClockingUseCase useCase = new RegisterOfflineClockingUseCase(
            new ClockingRegistration(store, new FakeEmployeeGateway(), new RecordingClockingPublisher()), Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void storesAPastClockingSentByATerminal() {
        Clocking yesterday = Clocking.in("E-001", NOW.minusDays(1), TERMINAL);
        assertEquals(Optional.of(yesterday), store.load(useCase.execute(yesterday)));
    }

    @Test
    void onlyTerminalsCanSendTheTimeAndNothingIsStored() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(Clocking.in("E-001", NOW, WEB)));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(Clocking.in("E-001", NOW, MOBILE)));
        assertTrue(store.all().isEmpty());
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
    void appliesTheCommonRegistrationRules() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(Clocking.in("E-999", NOW, TERMINAL)));
    }
}
