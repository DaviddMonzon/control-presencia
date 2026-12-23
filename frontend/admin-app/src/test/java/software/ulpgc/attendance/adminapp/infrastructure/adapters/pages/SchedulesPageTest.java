package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.ActiveAssignments;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SchedulesPageTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
    private static final ScheduleUse OFFICE = new ScheduleUse(FakeBackend.OFFICE, List.of(), new ActiveAssignments(List.of(new Assignment(new Assignee.Department("Oficina"), "s1", MONDAY, Optional.empty()))));

    private static SchedulesPage pageOf(LocalDate monday, Map<String, String> parameters) {
        return SchedulesPage.of(List.of(OFFICE), List.of(FakeBackend.ANA, FakeBackend.IVAN), monday, MONDAY, new Query("/schedules", parameters));
    }

    @Test
    void showsTheWeekWithItsLinks() {
        SchedulesPage page = pageOf(MONDAY, Map.of());
        assertEquals("21 – 27 diciembre 2026", page.week());
        assertEquals("/schedules?date=2026-12-14", page.previous());
        assertEquals("", page.today());
        assertEquals("28 diciembre 2026 – 3 enero 2027", pageOf(MONDAY.plusDays(7), Map.of()).week());
        assertEquals("/schedules", pageOf(MONDAY.plusDays(7), Map.of()).today());
    }

    @Test
    void filtersByNameAndDepartment() {
        assertEquals("1 horario", pageOf(MONDAY, Map.of("text", "ofi")).count());
        assertEquals("0 horarios", pageOf(MONDAY, Map.of("text", "planta")).count());
        assertEquals("0 horarios", pageOf(MONDAY, Map.of("department", "Urgencias")).count());
    }
}
