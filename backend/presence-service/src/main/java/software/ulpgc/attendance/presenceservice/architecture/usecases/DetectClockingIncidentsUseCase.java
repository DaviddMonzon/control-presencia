package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;

public class DetectClockingIncidentsUseCase {
    private static final Set<IncidentType> ALERTED = Set.of(LATE_ARRIVAL, SHORT_REST, OVERTIME, MISSING_BREAK);
    private final RetrievePresenceReportUseCase report;
    private final AlertStore alerts;
    private final Duration window;
    private final Clock clock;

    public DetectClockingIncidentsUseCase(RetrievePresenceReportUseCase report, AlertStore alerts, Duration window, Clock clock) {
        this.report = report;
        this.alerts = alerts;
        this.window = window;
        this.clock = clock;
    }

    public void execute(String employee, Clocking clocking) {
        if (isRecent(clocking)) incidentsOf(employee, clocking)
                .forEach(incident -> alerts.save(UUID.randomUUID().toString(), new Alert(employee, incident)));
    }

    private boolean isRecent(Clocking clocking) {
        return !clocking.time().isBefore(LocalDateTime.now(clock).minus(window));
    }

    private List<Incident> incidentsOf(String employee, Clocking clocking) {
        return report.execute(employee, clocking.time().toLocalDate().minusDays(1), clocking.time().toLocalDate()).incidents().stream()
                .filter(incident -> ALERTED.contains(incident.type()) && incident.time().equals(clocking.time())).toList();
    }
}
