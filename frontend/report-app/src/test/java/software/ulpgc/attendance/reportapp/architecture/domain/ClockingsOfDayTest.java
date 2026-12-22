package software.ulpgc.attendance.reportapp.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClockingsOfDayTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 17);

    @Test
    void exitOfANightShiftBelongsToTheDayItStarted() {
        Clocking entry = new Clocking(DAY.atTime(23, 0), true, "TERMINAL");
        Clocking exit = new Clocking(DAY.plusDays(1).atTime(7, 0), false, "TERMINAL");
        ClockingsOfDay clockings = new ClockingsOfDay(List.of(exit, entry));
        assertEquals(List.of(entry, exit), clockings.on(DAY));
        assertEquals(List.of(), clockings.on(DAY.plusDays(1)));
    }

    @Test
    void exitWithoutEntryBelongsToItsOwnDay() {
        Clocking exit = new Clocking(DAY.atTime(15, 0), false, "TERMINAL");
        assertEquals(List.of(exit), new ClockingsOfDay(List.of(exit)).on(DAY));
    }
}
