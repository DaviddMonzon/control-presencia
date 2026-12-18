package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.LATE_ARRIVAL;

public class DetectLateArrivalUseCase {
    private final RetrievePresenceReportUseCase report;
    private final AlertStore alerts;
    private final Duration window;
    private final Clock clock;

    public DetectLateArrivalUseCase(RetrievePresenceReportUseCase report, AlertStore alerts, Duration window, Clock clock) {
        this.report = report;
        this.alerts = alerts;
        this.window = window;
        this.clock = clock;
    }

    public void execute(String employee, Clocking clocking) {
        if (isRecentEntry(clocking)) lateArrivalOf(employee, clocking)
                .ifPresent(incident -> alerts.save(UUID.randomUUID().toString(), new Alert(employee, incident)));
    }

    private boolean isRecentEntry(Clocking clocking) {
        return clocking.isIn() && !clocking.time().isBefore(LocalDateTime.now(clock).minus(window));
    }

    private Optional<Incident> lateArrivalOf(String employee, Clocking clocking) {
        return report.execute(employee, clocking.time().toLocalDate().minusDays(1), clocking.time().toLocalDate()).incidents().stream()
                .filter(incident -> incident.is(LATE_ARRIVAL) && incident.time().equals(clocking.time())).findFirst();
    }
}
