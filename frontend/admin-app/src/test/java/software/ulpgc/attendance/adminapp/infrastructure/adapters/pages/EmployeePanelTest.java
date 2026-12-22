package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeePanelTest {
    @Test
    void explainsWhereTheScheduleComesFrom() {
        CurrentSchedule schedule = new CurrentSchedule("Oficina", new Assignment(new Assignee.Department("Oficina"), "s1", LocalDate.of(2026, 1, 5), Optional.empty()));
        EmployeePanel panel = EmployeePanel.of(FakeBackend.ANA, schedule, new Holders(List.of(FakeBackend.ANA)), "", "");
        assertEquals("Departamento Oficina", panel.through());
        assertEquals("Sin horario", EmployeePanel.of(FakeBackend.IVAN, null, new Holders(List.of()), "", "").schedule());
        assertEquals("30/11/2026", EmployeePanel.of(FakeBackend.IVAN, null, new Holders(List.of()), "", "").leaving());
    }

    @Test
    void lastDayIsChecked() {
        assertEquals("", EmployeePanel.errorOf(FakeBackend.ANA, "2026-12-31"));
        assertEquals("Falta el último día.", EmployeePanel.errorOf(FakeBackend.ANA, ""));
        assertEquals("Esa fecha no existe.", EmployeePanel.errorOf(FakeBackend.ANA, "2026-02-31"));
        assertEquals("La baja no puede ser anterior al alta (03/02/2025).", EmployeePanel.errorOf(FakeBackend.ANA, "2025-02-02"));
    }
}
