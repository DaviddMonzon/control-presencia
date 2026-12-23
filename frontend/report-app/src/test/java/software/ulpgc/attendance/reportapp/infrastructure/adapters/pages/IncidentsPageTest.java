package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncidentsPageTest {
    private static final LocalDate FRIDAY = LocalDate.of(2026, 12, 18);
    private static final PeriodForm PERIOD = new PeriodForm("2026-12-14", "2026-12-18", FRIDAY);
    private static final List<EmployeeIncident> INCIDENTS = List.of(new EmployeeIncident(FakeBackend.ANA, new Incident(IncidentType.ABSENCE, FRIDAY.atTime(8, 0))),
            new EmployeeIncident(FakeBackend.MARTA, new Incident(IncidentType.LATE_ARRIVAL, FRIDAY.atTime(12, 11))));

    private static IncidentsPage pageOf(Map<String, String> parameters) {
        return IncidentsPage.of(PERIOD, new FilterForm("", List.of()), INCIDENTS, new Query("/incidents", parameters));
    }

    @Test
    void showsEveryIncident() {
        IncidentsPage page = pageOf(Map.of());
        assertEquals("14 – 18 dic", page.range());
        assertEquals("2 incidencias", page.count());
        assertEquals("vie 18, 08:00", page.rows().getFirst().time());
        assertEquals("/report?day=2026-12-18T08%3A00&employee=0101&from=2026-12-14&to=2026-12-18", page.rows().getFirst().link());
    }

    @Test
    void typeFiltersTheRowsButNotTheCounts() {
        IncidentsPage page = pageOf(Map.of("type", "ABSENCE"));
        assertEquals("1 incidencia", page.count());
        assertEquals(2, page.types().getFirst().count());
        assertTrue(page.types().stream().filter(TypeCount::selected).allMatch(type -> type.label().equals("Ausencia")));
    }
}
