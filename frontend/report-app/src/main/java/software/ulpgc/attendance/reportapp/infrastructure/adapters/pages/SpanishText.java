package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;
import java.util.Set;

public class SpanishText {
    private static final Locale SPANISH = Locale.of("es", "ES");
    private static final Set<IncidentType> TIMED = Set.of(IncidentType.LATE_ARRIVAL, IncidentType.EARLY_DEPARTURE, IncidentType.UNSCHEDULED_WORK);

    public static String of(PresenceStatus status) {
        return switch (status) {
            case ABSENT -> "Ausente";
            case INCIDENT -> "Incidencia";
            case LATE -> "Retraso";
            case PENDING_EXIT -> "Salida pendiente";
            case PRESENT -> "Presente";
            case EXPECTED -> "Por llegar";
            case DAY_OFF -> "Libre";
        };
    }

    public static String of(IncidentType type) {
        return switch (type) {
            case LATE_ARRIVAL -> "Llegada tarde";
            case ABSENCE -> "Ausencia";
            case EARLY_DEPARTURE -> "Salida anticipada";
            case UNSCHEDULED_WORK -> "Trabajo fuera de horario";
            case OVERTIME -> "Horas extra";
            case MISSING_ENTRY -> "Falta entrada";
            case MISSING_EXIT -> "Falta salida";
            case SHORT_REST -> "Descanso menor de 12 h";
            case MISSING_BREAK -> "Sin pausa";
        };
    }

    public static String of(Incident incident) {
        return of(incident.type()) + (TIMED.contains(incident.type()) ? " " + date(incident.time(), "HH:mm") : "");
    }

    public static String date(TemporalAccessor time, String pattern) {
        return DateTimeFormatter.ofPattern(pattern, SPANISH).format(time);
    }

    public static String capitalized(String text) {
        return text.substring(0, 1).toUpperCase(SPANISH) + text.substring(1);
    }
}
