package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RetrieveAlertsUseCaseTest {
    private final InMemoryAlertStore store = new InMemoryAlertStore();

    @Test
    void noAlertsGivesAnEmptyResult() {
        assertTrue(new RetrieveAlertsUseCase(store).execute().isEmpty());
    }

    @Test
    void pendingAlertsKeepTheirArrivalOrder() {
        store.save("b", alert("E-002"));
        store.save("a", alert("E-001"));
        assertEquals(List.of("b", "a"), List.copyOf(new RetrieveAlertsUseCase(store).execute().keySet()));
    }

    static Alert alert(String employee) {
        return new Alert(employee, new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 1, 5, 8, 10)));
    }
}
