package software.ulpgc.attendance.clockingapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.IN;

class RegisterClockingUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final RegisterClockingUseCase useCase = new RegisterClockingUseCase(new ActiveEmployees(backend), backend,
            Clock.fixed(Instant.parse("2026-12-21T08:12:30.500Z"), ZoneId.of("UTC")));

    @Test
    void registersTheClockingWithTheTimeOfTheTerminal() {
        useCase.execute("0101", IN);
        assertEquals(List.of(new Clocking(LocalDateTime.of(2026, 12, 21, 8, 12, 30), IN)), backend.clockings);
    }

    @Test
    void unknownEmployeeIsNotRegistered() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("0499", IN));
        assertEquals(List.of(), backend.clockings);
    }
}
