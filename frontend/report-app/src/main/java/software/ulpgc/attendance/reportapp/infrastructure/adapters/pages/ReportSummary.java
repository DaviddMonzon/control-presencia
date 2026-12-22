package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;

import java.time.Duration;

public record ReportSummary(String scheduled, String worked, String days, String overtime, String deviation, String absences) {
    public static ReportSummary of(PresenceReport report) {
        Duration missed = report.missedByAbsence();
        return new ReportSummary(Hours.of(report.scheduled()), Hours.of(report.worked()),
                report.workedDays() == 1 ? "1 día con fichajes" : report.workedDays() + " días con fichajes", Hours.of(report.overtime()),
                Hours.signed(report.deviation()), missed.isZero() ? "" : Hours.of(missed) + " por ausencias");
    }
}
