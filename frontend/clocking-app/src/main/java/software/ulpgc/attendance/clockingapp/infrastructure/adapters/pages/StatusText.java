package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;

public class StatusText {
    private static final String OUTSIDE = "Fuera";

    public static String of(PresenceStatus status) {
        return switch (status) {
            case PENDING_EXIT -> "Salida pendiente";
            case ABSENT -> "Sin entrada";
            case INCIDENT -> "Incidencia";
            case LATE -> "Retraso";
            case PRESENT -> "Presente";
            case EXPECTED -> "Previsto";
            case DAY_OFF -> "Libre";
            case UNASSIGNED -> "Sin horario";
            case OUT_OF_SCHEDULE -> "Fuera de horario";
            case EARLY_DEPARTURE -> "Salida anticipada";
            case OVERTIME -> "Horas extra";
        };
    }

    public static String afterClocking(PresenceStatus status) {
        return status == PresenceStatus.ABSENT || status == PresenceStatus.DAY_OFF ? of(PresenceStatus.OUT_OF_SCHEDULE) : of(status);
    }

    public static String afterExit(PresenceStatus status) {
        return status == PresenceStatus.PRESENT ? OUTSIDE : afterClocking(status);
    }

    public static String beforeEntry(PresenceStatus status) {
        return status == PresenceStatus.PRESENT ? OUTSIDE : of(status);
    }

    public static boolean isWrong(PresenceStatus status) {
        return status == PresenceStatus.LATE || status == PresenceStatus.EARLY_DEPARTURE || status == PresenceStatus.INCIDENT;
    }
}
