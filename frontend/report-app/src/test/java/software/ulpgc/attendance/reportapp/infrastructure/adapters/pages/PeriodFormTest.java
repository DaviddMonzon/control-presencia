package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodFormTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);

    private static String errorOf(String from, String to) {
        return new PeriodForm(from, to, TODAY).error();
    }

    @Test
    void periodUntilTodayIsValid() {
        assertTrue(new PeriodForm("2026-12-01", "2026-12-21", TODAY).isValid());
    }

    @Test
    void usesTheDefaultDates() {
        PeriodForm form = PeriodForm.of(new Query("/incidents", Map.of("from", "2026-12-15")), TODAY.minusDays(6), TODAY);
        assertEquals(new Period(LocalDate.of(2026, 12, 15), TODAY), form.period());
    }

    @Test
    void explainsWhatIsWrong() {
        assertEquals("Esa fecha no existe.", errorOf("2026-02-31", "2026-12-21"));
        assertEquals("La fecha final es anterior a la inicial.", errorOf("2026-12-10", "2026-12-01"));
        assertEquals("Como máximo 31 días por consulta.", errorOf("2026-11-01", "2026-12-21"));
        assertEquals("La fecha final no puede ser posterior a hoy.", errorOf("2026-12-10", "2026-12-22"));
    }
}
