package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.WEB;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class RegisterClockingUseCaseTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 5, 8, 0, 42);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RegisterClockingUseCase useCase = new RegisterClockingUseCase(
            new ClockingRegistration(store, new FakeEmployeeGateway(), new RecordingClockingPublisher()), Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void theClockingTakesTheTimeOfTheServer() {
        String id = useCase.execute("E-001", IN, WEB);
        assertEquals(Optional.of(Clocking.in("E-001", NOW, WEB)), store.load(id));
    }

    @Test
    void appliesTheCommonRegistrationRules() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999", IN, WEB));
        assertThrows(IncoherentClockingException.class, () -> useCase.execute("E-001", OUT, WEB));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void terminalsCannotSkipTheirKeyByUsingTheTimeOfTheServer() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", IN, TERMINAL));
        assertTrue(store.all().isEmpty());
    }
}
