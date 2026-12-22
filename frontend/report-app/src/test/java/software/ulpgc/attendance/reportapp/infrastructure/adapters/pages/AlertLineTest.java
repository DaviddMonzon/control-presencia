package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlertLineTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    @Test
    void latestAlertComesFirstWithItsTypeAndTheNameOfTheEmployee() {
        Alert old = new Alert("a", "0101", new Incident(IncidentType.SHORT_REST, TODAY.minusDays(1).atTime(8, 9)));
        Alert recent = new Alert("b", "0999", new Incident(IncidentType.LATE_ARRIVAL, TODAY.atTime(8, 14)));
        assertEquals(List.of(new AlertLine("b", "0999", "Llegada tarde · 08:14"), new AlertLine("a", "Ana Suárez", "Descanso menor de 12 h · jue 17, 08:09")),
                AlertLine.of(List.of(old, recent), List.of(FakeBackend.ANA), TODAY));
    }
}
