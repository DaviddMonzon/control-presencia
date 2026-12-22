package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.Shift;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleDescriptionTest {
    private static final LocalDate START = LocalDate.of(2026, 1, 5);

    @Test
    void describesAContinuousSchedule() {
        assertEquals("Continuo", ScheduleDescription.typeOf(FakeBackend.OFFICE.schedule()));
        assertEquals("Lunes a viernes, un tramo", ScheduleDescription.shortOf(FakeBackend.OFFICE.schedule()));
        assertEquals("Lunes a viernes · 08:00 – 15:00", ScheduleDescription.longOf(FakeBackend.OFFICE.schedule()));
    }

    @Test
    void daysThatAreNotConsecutiveAreListed() {
        Schedule split = new SplitSchedule("Tienda", Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), FakeBackend.MORNING, new TimeSlot(LocalTime.of(17, 0), Duration.ofHours(3)));
        assertEquals("Lunes, viernes · 08:00 – 15:00 y 17:00 – 20:00", ScheduleDescription.longOf(split));
    }

    @Test
    void describesARotationWithItsDaysOff() {
        Schedule rotating = new RotatingSchedule("Planta", START, List.of(Optional.of(new Shift("Mañana", FakeBackend.MORNING)), Optional.empty()));
        assertEquals("2 días que se repiten", ScheduleDescription.shortOf(rotating));
        assertEquals("Mañana 08:00 · Libre · se repite desde el 05/01/2026", ScheduleDescription.longOf(rotating));
    }

    @Test
    void describesAGuard() {
        assertEquals("un día de cada 4", ScheduleDescription.shortOf(new OnCallSchedule("Urgencias", START, 4, FakeBackend.MORNING)));
    }
}
