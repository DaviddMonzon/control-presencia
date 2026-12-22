package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SpanishTime {
    private static final Locale SPANISH = Locale.of("es", "ES");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", SPANISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static String day(LocalDateTime time) {
        String day = time.format(DAY);
        return day.substring(0, 1).toUpperCase(SPANISH) + day.substring(1);
    }

    public static String time(LocalDateTime time) {
        return time.format(TIME);
    }

    public static String elapsed(Duration duration) {
        if (duration.toHours() == 0) return duration.toMinutes() + " min";
        return duration.toHours() + " h %02d".formatted(duration.toMinutesPart());
    }
}
