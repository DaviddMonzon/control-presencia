package software.ulpgc.attendance.clockingapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.OUT;
import static software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus.EXPECTED;
import static software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus.PRESENT;

class RetrieveWorkdayUseCaseTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final FakeBackend backend = new FakeBackend();

    private Workday workdayAt(LocalDateTime now) {
        Clock clock = Clock.fixed(now.atZone(ZoneId.of("UTC")).toInstant(), ZoneId.of("UTC"));
        return new RetrieveWorkdayUseCase(new ActiveEmployees(backend), backend, backend, backend, clock).execute("0101");
    }

    @Test
    void offersTheEntryBeforeTheFirstClocking() {
        backend.periods.add(new ScheduledPeriod(TODAY.atTime(8, 0), TODAY.atTime(15, 0)));
        Workday workday = workdayAt(TODAY.atTime(7, 58));
        assertEquals(IN, workday.next());
        assertEquals(Optional.of(EXPECTED), workday.status());
        assertEquals(backend.periods, workday.scheduled());
    }

    @Test
    void offersTheExitAfterTheEntry() {
        backend.clockings.add(new Clocking(TODAY.atTime(8, 0), IN));
        assertEquals(OUT, workdayAt(TODAY.atTime(11, 0)).next());
    }

    @Test
    void nightShiftIsShownWithTheDayItStarted() {
        LocalDate yesterday = TODAY.minusDays(1);
        backend.clockings.add(new Clocking(yesterday.atTime(23, 0), IN));
        backend.periods.add(new ScheduledPeriod(yesterday.atTime(23, 0), TODAY.atTime(7, 0)));
        backend.statuses.put(yesterday, PRESENT);
        Workday workday = workdayAt(TODAY.atTime(7, 1));
        assertEquals(OUT, workday.next());
        assertEquals(Optional.of(PRESENT), workday.status());
        assertEquals(backend.periods, workday.scheduled());
    }

    @Test
    void dayAfterLeavingOnlyAllowsTheExitOfTheLastNight() {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.of(TODAY.minusDays(1)));
        assertThrows(ClockingNotAllowedException.class, () -> workdayAt(TODAY.atTime(6, 0)));
        backend.clockings.add(new Clocking(TODAY.minusDays(1).atTime(22, 0), IN));
        assertEquals(OUT, workdayAt(TODAY.atTime(6, 0)).next());
    }

    @Test
    void clockingsOfYesterdayAreNotShownToday() {
        backend.clockings.add(new Clocking(TODAY.minusDays(1).atTime(8, 0), IN));
        backend.clockings.add(new Clocking(TODAY.minusDays(1).atTime(15, 0), OUT));
        assertEquals(List.of(), workdayAt(TODAY.atTime(8, 0)).clockings());
    }

    @Test
    void presenceServiceDownDoesNotPreventClocking() {
        backend.isPresenceDown = true;
        Workday workday = workdayAt(TODAY.atTime(8, 0));
        assertEquals(Optional.empty(), workday.status());
        assertEquals(IN, workday.next());
    }
}
