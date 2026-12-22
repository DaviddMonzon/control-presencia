package software.ulpgc.attendance.reportapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresenceReportTest {
    private static Presence day(PresenceStatus status, int scheduled, int worked) {
        return new Presence(LocalDate.of(2026, 12, 1), status, Duration.ofHours(scheduled), Duration.ofHours(worked), Duration.ofHours(worked - scheduled), List.of());
    }

    @Test
    void countsWorkedDaysAndHoursMissedByAbsence() {
        PresenceReport report = new PresenceReport(Duration.ZERO, Duration.ZERO, Duration.ZERO, Duration.ZERO,
                List.of(day(PresenceStatus.PRESENT, 7, 7), day(PresenceStatus.ABSENT, 7, 0), day(PresenceStatus.DAY_OFF, 0, 0)));
        assertEquals(1, report.workedDays());
        assertEquals(Duration.ofHours(7), report.missedByAbsence());
    }
}
