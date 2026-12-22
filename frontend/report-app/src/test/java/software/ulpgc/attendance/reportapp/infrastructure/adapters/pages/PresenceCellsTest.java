package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresenceCellsTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 18);

    @Test
    void lateDayIsWrongAndExplained() {
        Presence late = FakeBackend.presence(DAY, PresenceStatus.LATE, 7, 6, new Incident(IncidentType.LATE_ARRIVAL, DAY.atTime(8, 14)));
        assertEquals(new PresenceCells("Retraso", true, false, "7:00", "6:00", "−1:00", new Bar(98, 84), List.of("Llegada tarde 08:14")), PresenceCells.of(late, Duration.ofHours(10)));
    }

    @Test
    void dayWithoutExitHasNoDeviationYet() {
        assertEquals("—", PresenceCells.of(FakeBackend.presence(DAY, PresenceStatus.PENDING_EXIT, 8, 0), Duration.ofHours(10)).deviation());
    }

    @Test
    void scaleGrowsWithTheLongestDay() {
        assertEquals(Duration.ofHours(24), Bar.scaleOf(List.of(FakeBackend.presence(DAY, PresenceStatus.PRESENT, 24, 24))));
        assertEquals(Duration.ofHours(10), Bar.scaleOf(List.of(FakeBackend.presence(DAY, PresenceStatus.PRESENT, 7, 7))));
    }
}
