package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveIncidentsUseCaseTest {
    private static final Period PERIOD = new Period(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18));
    private final FakeBackend backend = new FakeBackend();

    @Test
    void latestIncidentsComeFirst() {
        Incident absence = new Incident(IncidentType.ABSENCE, PERIOD.from().atTime(8, 0));
        Incident late = new Incident(IncidentType.LATE_ARRIVAL, PERIOD.to().atTime(12, 11));
        backend.incidents.put("0101", List.of(absence));
        backend.incidents.put("0201", List.of(late));
        RetrieveIncidentsUseCase useCase = new RetrieveIncidentsUseCase(backend, backend);
        assertEquals(List.of(new EmployeeIncident(FakeBackend.MARTA, late), new EmployeeIncident(FakeBackend.ANA, absence)), useCase.execute(PERIOD, new EmployeeFilter("", "")));
        assertEquals(1, useCase.execute(PERIOD, new EmployeeFilter("ana", "")).size());
    }
}
