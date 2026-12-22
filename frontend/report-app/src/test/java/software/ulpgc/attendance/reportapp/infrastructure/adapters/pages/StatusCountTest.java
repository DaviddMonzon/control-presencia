package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusCountTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 18);
    private static final List<EmployeePresence> ROWS = List.of(new EmployeePresence(FakeBackend.ANA, FakeBackend.presence(DAY, PresenceStatus.ABSENT, 7, 0)));

    private static StatusCount absences(Query query) {
        return StatusCount.of(ROWS, query, false).get(2);
    }

    @Test
    void countsAndLinksToTheFilter() {
        assertEquals(new StatusCount("Ausentes", 1, true, false, "/day?status=ABSENT"), absences(new Query("/day", Map.of())));
    }

    @Test
    void selectedCountLinksBackToEverybody() {
        assertEquals(new StatusCount("Ausentes", 1, true, true, "/day"), absences(new Query("/day", Map.of("status", "ABSENT"))));
    }

    @Test
    void expectedIsOnlyShownToday() {
        assertEquals(6, StatusCount.of(ROWS, new Query("/day", Map.of()), false).size());
        assertEquals(7, StatusCount.of(ROWS, new Query("/day", Map.of()), true).size());
    }
}
