package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;

public class StatusText {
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
        };
    }

    public static String afterClocking(PresenceStatus status) {
        return status == PresenceStatus.ABSENT || status == PresenceStatus.DAY_OFF ? "Fuera de horario" : of(status);
    }

    public static boolean isWrong(PresenceStatus status) {
        return status == PresenceStatus.LATE || status == PresenceStatus.INCIDENT;
    }
}
