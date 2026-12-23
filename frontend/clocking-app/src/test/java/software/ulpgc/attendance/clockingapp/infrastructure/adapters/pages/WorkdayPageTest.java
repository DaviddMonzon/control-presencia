package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;
import software.ulpgc.attendance.clockingapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkdayPageTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private static final List<ScheduledPeriod> OFFICE = List.of(new ScheduledPeriod(TODAY.atTime(8, 0), TODAY.atTime(15, 0)));

    private static WorkdayPage before(Optional<PresenceStatus> status, List<ScheduledPeriod> scheduled) {
        return WorkdayPage.of(new Workday(FakeBackend.ANA, TODAY.atTime(7, 55), Optional.empty(), status, scheduled, List.of()), "");
    }

    @Test
    void offersTheEntryWithTheScheduleOfToday() {
        WorkdayPage page = before(Optional.of(PresenceStatus.EXPECTED), OFFICE);
        assertTrue(page.entry());
        assertEquals("Previsto", page.status());
        assertEquals("Tu horario de hoy: 08:00 – 15:00", page.detail());
        assertEquals(List.of(new DayEvent("08:00", "Inicio previsto", true), new DayEvent("15:00", "Fin previsto", true)), page.events());
    }

    @Test
    void splitScheduleShowsBothPeriods() {
        List<ScheduledPeriod> split = List.of(new ScheduledPeriod(TODAY.atTime(12, 0), TODAY.atTime(16, 0)), new ScheduledPeriod(TODAY.atTime(20, 0), TODAY.plusDays(1).atStartOfDay()));
        assertEquals("Tu horario de hoy: 12:00 – 16:00 y 20:00 – 00:00", before(Optional.of(PresenceStatus.EXPECTED), split).detail());
    }

    @Test
    void employeeWithoutScheduleIsToldSo() {
        WorkdayPage page = before(Optional.of(PresenceStatus.UNASSIGNED), List.of());
        assertEquals("", page.status());
        assertEquals("Hoy no tienes horario asignado.", page.detail());
    }

    @Test
    void unknownStatusIsLeftOut() {
        assertEquals("", before(Optional.empty(), List.of()).status() + before(Optional.empty(), List.of()).detail());
    }

    @Test
    void employeeWhoHasLeftIsShownOutside() {
        assertEquals("Fuera", before(Optional.of(PresenceStatus.PRESENT), OFFICE).status());
    }

    @Test
    void exitOfTheShiftOfYesterdayDoesNotHideTheStartOfToday() {
        Clocking exit = new Clocking(TODAY.atTime(0, 4), ClockingType.OUT);
        WorkdayPage page = WorkdayPage.of(new Workday(FakeBackend.ANA, TODAY.atTime(7, 55), Optional.empty(), Optional.of(PresenceStatus.EXPECTED), OFFICE, List.of(exit)), "");
        assertEquals(List.of(new DayEvent("00:04", "Salida", false), new DayEvent("08:00", "Inicio previsto", true), new DayEvent("15:00", "Fin previsto", true)), page.events());
    }

    @Test
    void offersTheExitWithTheTimeInside() {
        Clocking entry = new Clocking(TODAY.atTime(8, 12), ClockingType.IN);
        WorkdayPage page = WorkdayPage.of(new Workday(FakeBackend.ANA, TODAY.atTime(11, 42), Optional.of(entry), Optional.of(PresenceStatus.PRESENT), OFFICE, List.of(entry)), "");
        assertFalse(page.entry());
        assertEquals("Dentro desde las 08:12 · Llevas 3 h 30", page.detail());
        assertEquals(List.of(new DayEvent("08:12", "Entrada", false), new DayEvent("15:00", "Fin previsto", true)), page.events());
    }
}
