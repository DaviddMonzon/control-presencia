package software.ulpgc.attendance.clockingapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.RegisteredClocking;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.OUT;
import static software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus.LATE;
import static software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus.PRESENT;

class RetrieveLastClockingUseCaseTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveLastClockingUseCase useCase = new RetrieveLastClockingUseCase(new ActiveEmployees(backend), backend, backend,
            Clock.fixed(Instant.parse("2026-12-21T08:12:30Z"), ZoneId.of("UTC")));

    @Test
    void thereIsNothingToConfirmWithoutClockings() {
        assertEquals(Optional.empty(), useCase.execute("0101"));
    }

    @Test
    void confirmsTheLastClockingWithItsStatus() {
        Clocking entry = new Clocking(TODAY.atTime(8, 12), IN);
        backend.clockings.add(entry);
        backend.statuses.put(TODAY, LATE);
        assertEquals(Optional.of(new RegisteredClocking(FakeBackend.ANA, entry, Optional.of(LATE))), useCase.execute("0101"));
    }

    @Test
    void exitOfANightShiftTakesTheStatusOfTheDayItStarted() {
        backend.clockings.add(new Clocking(TODAY.minusDays(1).atTime(23, 0), IN));
        backend.clockings.add(new Clocking(TODAY.atTime(7, 0), OUT));
        backend.statuses.put(TODAY.minusDays(1), PRESENT);
        assertEquals(Optional.of(PRESENT), useCase.execute("0101").flatMap(RegisteredClocking::status));
    }

    @Test
    void presenceServiceDownLeavesTheStatusOut() {
        backend.clockings.add(new Clocking(TODAY.atTime(8, 12), IN));
        backend.isPresenceDown = true;
        assertEquals(Optional.of(Optional.empty()), useCase.execute("0101").map(RegisteredClocking::status));
    }
}
