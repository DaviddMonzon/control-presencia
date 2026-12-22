package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Shift;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleFormTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 1, 5);
    private static final SlotForm LUNCH = new SlotForm("12:00", "4");

    private static ScheduleForm form(ScheduleType type, SlotForm second, String every, List<ShiftForm> rotation) {
        return new ScheduleForm(type, "Prueba", List.of("TUESDAY"), LUNCH, second, "2026-01-05", every, rotation);
    }

    @Test
    void defaultFormOnlyNeedsAName() {
        assertEquals(Map.of("name", "Falta el nombre."), ScheduleForm.empty(TODAY).validate());
    }

    @Test
    void splitScheduleNeedsABreak() {
        assertEquals(Map.of("second", "El primer tramo acaba a las 16:00: el segundo tiene que empezar después."), form(ScheduleType.SPLIT, new SlotForm("16:00", "4"), "", List.of()).validate());
        ScheduleForm valid = form(ScheduleType.SPLIT, new SlotForm("20:00", "4"), "", List.of());
        assertEquals(Map.of(), valid.validate());
        assertEquals(new SplitSchedule("Prueba", Set.of(DayOfWeek.TUESDAY), new TimeSlot(LocalTime.NOON, Duration.ofHours(4)), new TimeSlot(LocalTime.of(20, 0), Duration.ofHours(4))), valid.toSchedule());
    }

    @Test
    void wrongSlotsAreExplained() {
        for (String length : List.of("", "0", "24.5", "abc"))
            assertEquals("La duración tiene que estar entre 1 minuto y 24 horas.", form(ScheduleType.CONTINUOUS, LUNCH, "", List.of()).validate().getOrDefault("first",
                    new ScheduleForm(ScheduleType.CONTINUOUS, "Prueba", List.of("MONDAY"), new SlotForm("08:00", length), LUNCH, "", "", List.of()).validate().get("first")), length);
    }

    @Test
    void halfHoursAreAccepted() {
        assertEquals(Duration.ofMinutes(450), new SlotForm("08:00", "7.5").toSlot().length());
        assertEquals(Duration.ofMinutes(450), new SlotForm("08:00", "7,5").toSlot().length());
    }

    @Test
    void rotationNeedsAShiftWithName() {
        assertEquals("Añade al menos un turno.", form(ScheduleType.ROTATING, LUNCH, "", List.of()).withDay(true).validate().get("rotation"));
        assertEquals("Falta el nombre del turno del día 2.", form(ScheduleType.ROTATING, LUNCH, "", List.of()).withDay(true).withDay(false).validate().get("rotation"));
    }

    @Test
    void rotationKeepsItsDaysOff() {
        ScheduleForm form = form(ScheduleType.ROTATING, LUNCH, "", List.of(new ShiftForm(0, 1, false, "Mañana", LUNCH))).withDay(true).withDay(true).withoutDay(1);
        assertEquals(Map.of(), form.validate());
        assertEquals(new RotatingSchedule("Prueba", TODAY, List.of(Optional.of(new Shift("Mañana", LUNCH.toSlot())), Optional.empty())), form.toSchedule());
    }

    @Test
    void guardNeedsItsCycle() {
        assertEquals(Map.of("every", "Falta cada cuántos días hay guardia."), form(ScheduleType.ON_CALL, LUNCH, "", List.of()).validate());
        assertEquals(new OnCallSchedule("Prueba", TODAY, 4, LUNCH.toSlot()), form(ScheduleType.ON_CALL, LUNCH, "4", List.of()).toSchedule());
    }

    @Test
    void weekNeedsADay() {
        assertEquals("Marca al menos un día.", new ScheduleForm(ScheduleType.CONTINUOUS, "Prueba", List.of(), LUNCH, LUNCH, "", "", List.of()).validate().get("days"));
    }
}
