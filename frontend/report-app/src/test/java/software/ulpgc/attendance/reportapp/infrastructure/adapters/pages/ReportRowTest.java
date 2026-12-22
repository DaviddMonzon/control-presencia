package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportRowTest {
    private static final LocalDate FRIDAY = LocalDate.of(2026, 12, 4);

    @Test
    void consecutiveDaysOffAreJoined() {
        List<Presence> days = List.of(FakeBackend.presence(FRIDAY, PresenceStatus.PRESENT, 7, 7), FakeBackend.presence(FRIDAY.plusDays(1), PresenceStatus.DAY_OFF, 0, 0),
                FakeBackend.presence(FRIDAY.plusDays(2), PresenceStatus.DAY_OFF, 0, 0), FakeBackend.presence(FRIDAY.plusDays(3), PresenceStatus.PRESENT, 7, 7));
        List<ReportRow> rows = ReportRow.of(days, FRIDAY, new Query("/report", Map.of("employee", "0101")));
        assertEquals(List.of("Vie 04", "Sáb 05 – Dom 06", "Lun 07"), rows.stream().map(ReportRow::day).toList());
        assertEquals("/report?day=2026-12-04&employee=0101", rows.getFirst().link());
        assertTrue(rows.getFirst().selected());
    }
}
