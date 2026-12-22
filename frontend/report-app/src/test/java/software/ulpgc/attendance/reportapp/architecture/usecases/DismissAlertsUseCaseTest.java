package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DismissAlertsUseCaseTest {
    @Test
    void dismissesEveryGivenAlert() {
        FakeBackend backend = new FakeBackend();
        Incident late = new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 12, 18, 8, 14));
        backend.alerts.addAll(List.of(new Alert("a", "0101", late), new Alert("b", "0101", late), new Alert("c", "0201", late)));
        new DismissAlertsUseCase(backend.alertGateway()).execute(List.of("a", "b"));
        assertEquals(List.of("c"), backend.alerts.stream().map(Alert::id).toList());
    }
}
