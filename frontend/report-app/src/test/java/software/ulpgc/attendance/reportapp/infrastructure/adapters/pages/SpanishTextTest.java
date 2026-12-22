package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpanishTextTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 18, 8, 14);

    @Test
    void writesDatesInSpanish() {
        assertEquals("viernes 18 diciembre", SpanishText.date(TIME, "EEEE d MMMM"));
        assertEquals("Vie 18", SpanishText.capitalized(SpanishText.date(TIME, "EEE dd")));
    }

    @Test
    void lateArrivalShowsItsTime() {
        assertEquals("Llegada tarde 08:14", SpanishText.of(new Incident(IncidentType.LATE_ARRIVAL, TIME)));
        assertEquals("Trabajo fuera de horario 08:14", SpanishText.of(new Incident(IncidentType.UNSCHEDULED_WORK, TIME)));
        assertEquals("Ausencia", SpanishText.of(new Incident(IncidentType.ABSENCE, TIME)));
    }
}
