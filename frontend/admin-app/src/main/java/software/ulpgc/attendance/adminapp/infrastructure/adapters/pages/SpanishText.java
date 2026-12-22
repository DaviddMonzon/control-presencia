package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;

public class SpanishText {
    private static final Locale SPANISH = Locale.of("es", "ES");

    public static String date(TemporalAccessor time, String pattern) {
        return DateTimeFormatter.ofPattern(pattern, SPANISH).format(time);
    }

    public static String date(LocalDate date) {
        return date(date, "dd/MM/yyyy");
    }

    public static String day(DayOfWeek day) {
        return date(day, "EEEE");
    }

    public static String capitalized(String text) {
        return text.substring(0, 1).toUpperCase(SPANISH) + text.substring(1);
    }

    public static String counted(int count, String one, String many) {
        return count + " " + (count == 1 ? one : many);
    }
}
