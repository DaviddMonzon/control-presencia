package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.util.List;

public record StatusCount(String label, long count, boolean wrong, boolean selected, String link) {
    private static final List<PresenceStatus> ORDER = List.of(PresenceStatus.PRESENT, PresenceStatus.LATE, PresenceStatus.ABSENT, PresenceStatus.PENDING_EXIT,
            PresenceStatus.INCIDENT, PresenceStatus.EXPECTED, PresenceStatus.DAY_OFF);

    public static List<StatusCount> of(List<EmployeePresence> rows, Query query, boolean today) {
        return ORDER.stream().filter(status -> today || status != PresenceStatus.EXPECTED).map(status -> of(status, rows, query)).toList();
    }

    private static StatusCount of(PresenceStatus status, List<EmployeePresence> rows, Query query) {
        long count = rows.stream().filter(row -> row.presence().is(status)).count();
        boolean selected = query.get("status").equals(status.name());
        return new StatusCount(pluralOf(status), count, count > 0 && isWrong(status), selected, query.with("status", selected ? "" : status.name()).toString());
    }

    private static boolean isWrong(PresenceStatus status) {
        return status == PresenceStatus.ABSENT || status == PresenceStatus.LATE || status == PresenceStatus.INCIDENT;
    }

    private static String pluralOf(PresenceStatus status) {
        return switch (status) {
            case PRESENT -> "Presentes";
            case LATE -> "Retrasos";
            case ABSENT -> "Ausentes";
            case INCIDENT -> "Incidencias";
            case DAY_OFF -> "Libres";
            case PENDING_EXIT, EXPECTED -> SpanishText.of(status);
        };
    }
}
