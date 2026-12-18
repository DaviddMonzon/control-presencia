package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PresenceReportTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private static final Incident LATE = new Incident(IncidentType.LATE_ARRIVAL, DAY.atTime(8, 10));
    private static final Incident ABSENCE = new Incident(IncidentType.ABSENCE, DAY.plusDays(1).atTime(8, 0));

    private static Presence presence(LocalDate date, int scheduled, int worked, Incident... incidents) {
        return new Presence(date, PresenceStatus.PRESENT, Duration.ofHours(scheduled), Duration.ofHours(worked),
                Duration.ofHours(Math.max(0, worked - 9)), List.of(incidents));
    }

    @Test
    void needsItsDays() {
        assertThrows(IllegalArgumentException.class, () -> new PresenceReport(null));
    }

    @Test
    void addsUpTheTimesOfItsDays() {
        PresenceReport report = new PresenceReport(List.of(presence(DAY, 7, 8), presence(DAY.plusDays(1), 7, 0)));
        assertEquals(Duration.ofHours(14), report.scheduled());
        assertEquals(Duration.ZERO, report.overtime());
        assertEquals(Duration.ofHours(8), report.worked());
        assertEquals(Duration.ofHours(-6), report.deviation());
    }

    @Test
    void gathersTheIncidentsOfItsDaysInOrder() {
        PresenceReport report = new PresenceReport(List.of(presence(DAY, 7, 7, LATE), presence(DAY.plusDays(1), 7, 0, ABSENCE)));
        assertEquals(List.of(LATE, ABSENCE), report.incidents());
    }

    @Test
    void emptyReportHasNoTime() {
        assertEquals(Duration.ZERO, new PresenceReport(List.of()).deviation());
    }

    @Test
    void addsUpTheOvertimeOfItsDays() {
        PresenceReport report = new PresenceReport(List.of(presence(DAY, 7, 11), presence(DAY.plusDays(1), 7, 10)));
        assertEquals(Duration.ofHours(3), report.overtime());
    }
}
