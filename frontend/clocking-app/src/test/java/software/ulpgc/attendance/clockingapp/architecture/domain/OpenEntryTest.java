package software.ulpgc.attendance.clockingapp.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.OUT;

class OpenEntryTest {
    private static LocalDateTime at(int day, int hour) {
        return LocalDateTime.of(2026, 12, day, hour, 0);
    }

    private static Optional<Clocking> openEntry(List<Clocking> clockings, List<ScheduledPeriod> scheduled, LocalDateTime now) {
        return new OpenEntry(clockings, scheduled).at(now);
    }

    @Test
    void nobodyIsInsideWithoutClockings() {
        assertEquals(Optional.empty(), openEntry(List.of(), List.of(), at(21, 9)));
    }

    @Test
    void entryOfTodayIsOpen() {
        Clocking entry = new Clocking(at(21, 8), IN);
        assertEquals(Optional.of(entry), openEntry(List.of(entry), List.of(), at(21, 9)));
    }

    @Test
    void exitClosesTheEntry() {
        assertEquals(Optional.empty(), openEntry(List.of(new Clocking(at(21, 8), IN), new Clocking(at(21, 9), OUT)), List.of(), at(21, 10)));
    }

    @Test
    void nightEntryIsStillOpenTheNextMorning() {
        Clocking entry = new Clocking(at(20, 23), IN);
        assertEquals(Optional.of(entry), openEntry(List.of(entry), List.of(new ScheduledPeriod(at(20, 23), at(21, 7))), at(21, 7)));
    }

    @Test
    void guardEntryIsOpenUntilTheGuardEnds() {
        Clocking entry = new Clocking(at(20, 8), IN);
        assertEquals(Optional.of(entry), openEntry(List.of(entry), List.of(new ScheduledPeriod(at(20, 8), at(21, 8))), at(21, 9)));
    }

    @Test
    void exitForgottenYesterdayDoesNotBlockTheEntryOfToday() {
        List<ScheduledPeriod> office = List.of(new ScheduledPeriod(at(20, 8), at(20, 15)), new ScheduledPeriod(at(21, 8), at(21, 15)));
        assertEquals(Optional.empty(), openEntry(List.of(new Clocking(at(20, 8), IN)), office, at(21, 8)));
    }
}
