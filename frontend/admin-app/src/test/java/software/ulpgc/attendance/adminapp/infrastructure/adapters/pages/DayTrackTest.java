package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DayTrackTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 21);
    private static final Schedule ROTATING = new RotatingSchedule("Planta", DAY, List.of());

    private static ScheduledPeriod period(String label, int fromHour, int hours) {
        return new ScheduledPeriod(label, DAY.atTime(fromHour, 0), DAY.atTime(fromHour, 0).plusHours(hours));
    }

    @Test
    void officeDayIsDrawnFromEightToThree() {
        DayTrack track = DayTrack.of(DAY, DAY, List.of(period("Oficina", 8, 7)), FakeBackend.OFFICE.schedule());
        assertEquals(new DayTrack("Lun 21", true, false, "08–15 h", List.of(new Segment("33.33", "29.17", false, "08:00 – 15:00", false))), track);
    }

    @Test
    void nightShiftIsCutAtMidnightAndContinuesTheNextDay() {
        List<ScheduledPeriod> night = List.of(period("Noche", 23, 8));
        DayTrack first = DayTrack.of(DAY, DAY, night, ROTATING);
        DayTrack second = DayTrack.of(DAY.plusDays(1), DAY, night, ROTATING);
        assertEquals("Noche 23:00", first.text());
        assertEquals(new Segment("95.83", "4.17", false, "Noche 23:00 – 07:00", true), first.segments().getFirst());
        assertEquals("Sale a las 07:00", second.text());
        assertEquals(new Segment("0.00", "29.17", true, "… hasta 07:00", false), second.segments().getFirst());
    }

    @Test
    void splitDayShowsBothSlotsWithTheirMinutesWhenNeeded() {
        ScheduledPeriod late = new ScheduledPeriod("Restaurante", DAY.atTime(19, 30), DAY.plusDays(1).atStartOfDay());
        assertEquals("12–16 · 19:30–24 h", DayTrack.of(DAY, DAY, List.of(period("Restaurante", 12, 4), late), FakeBackend.OFFICE.schedule()).text());
    }

    @Test
    void midnightIsZeroAtTheStartAndTwentyFourAtTheEnd() {
        assertEquals("00–08 · 16–24 h", DayTrack.of(DAY, DAY, List.of(period("Vigilancia", 0, 8), period("Vigilancia", 16, 8)), FakeBackend.OFFICE.schedule()).text());
    }

    @Test
    void holidayShowsItsName() {
        assertEquals("Festivo · Navidad", DayTrack.of(DAY, DAY, List.of(), ROTATING).onHoliday("Navidad").text());
    }

    @Test
    void dayWithoutPeriodsIsFree() {
        assertEquals(new DayTrack("Lun 21", false, true, "Libre", List.of()), DayTrack.of(DAY, DAY.plusDays(1), List.of(), ROTATING));
    }
}
