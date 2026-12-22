package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record PeriodForm(String from, String to, LocalDate today) {
    public static PeriodForm of(Query query, LocalDate from, LocalDate today) {
        return new PeriodForm(query.get("from", from.toString()), query.get("to", today.toString()), today);
    }

    public String error() {
        if (!isDate(from) || !isDate(to)) return "Esa fecha no existe.";
        if (period().isReversed()) return "La fecha final es anterior a la inicial.";
        if (period().isTooLong()) return "Como máximo " + Period.MAX_DAYS + " días por consulta.";
        return period().endsAfter(today) ? "La fecha final no puede ser posterior a hoy." : "";
    }

    public boolean isValid() {
        return error().isEmpty();
    }

    public Period period() {
        return new Period(LocalDate.parse(from), LocalDate.parse(to));
    }

    private static boolean isDate(String text) {
        try {
            LocalDate.parse(text);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
