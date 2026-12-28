package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeReport;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportPageTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 18);
    private static final PeriodForm PERIOD = new PeriodForm("2026-12-01", "2026-12-18", DAY);

    private static ReportPage pageOf(Employee employee, List<Presence> days) {
        PresenceReport report = new PresenceReport(Duration.ofHours(14), Duration.ofHours(7), Duration.ZERO, Duration.ofHours(-7), days);
        return ReportPage.of(new EmployeeReport(employee, report), PERIOD, List.of(employee), DAY, List.of(), new Query("/report", Map.of()));
    }

    @Test
    void summarizesTheReport() {
        ReportPage page = pageOf(FakeBackend.ANA, List.of(FakeBackend.presence(DAY.minusDays(1), PresenceStatus.PRESENT, 7, 7), FakeBackend.presence(DAY, PresenceStatus.ABSENT, 7, 0)));
        assertEquals(new ReportSummary("14:00", "7:00", "1 día con fichajes", "—", "−7:00", "7:00 por ausencias"), page.summary());
        assertEquals("/records/0101/2026-12.csv", page.csv());
        assertEquals("", page.message());
    }

    @Test
    void explainsThatThereIsNoSchedule() {
        assertEquals("Ana Suárez no tiene horario asignado entre esas fechas. Asígnale uno en Administración.", pageOf(FakeBackend.ANA, List.of()).message());
    }

    @Test
    void explainsThatTheEmployeeHadLeft() {
        Employee former = new Employee("0402", "Iván", "Medina", "Urgencias", LocalDate.of(2026, 3, 1), Optional.of(LocalDate.of(2026, 11, 30)));
        assertEquals("Iván Medina no trabajaba en esas fechas: está de baja desde el 30/11/2026.", pageOf(former, List.of()).message());
    }

    @Test
    void readsTheCodeOfASuggestionOrTypedByHand() {
        assertEquals("0101", ReportPage.codeIn("Ana Suárez · 0101", List.of(FakeBackend.ANA)));
        assertEquals("0101", ReportPage.codeIn("0101", List.of(FakeBackend.ANA)));
    }

    @Test
    void findsThePersonByNameUnlessSeveralMatch() {
        Employee namesake = new Employee("0109", "Ana", "Vega", "Planta", DAY, Optional.empty());
        assertEquals("0101", ReportPage.codeIn("suarez", List.of(FakeBackend.ANA, namesake)));
        assertEquals("Ana", ReportPage.codeIn("Ana", List.of(FakeBackend.ANA, namesake)));
    }
}
