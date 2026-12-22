package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.time.Duration;

public class Hours {
    public static String of(Duration duration) {
        return duration.isZero() ? "—" : clock(duration);
    }

    public static String signed(Duration duration) {
        Duration minutes = Duration.ofMinutes(Math.abs(duration.toMinutes()));
        if (minutes.isZero()) return "0:00";
        return (duration.isNegative() ? "−" : "+") + clock(minutes);
    }

    public static String difference(Duration worked, Duration scheduled) {
        return signed(Duration.ofMinutes(worked.toMinutes() - scheduled.toMinutes()));
    }

    private static String clock(Duration duration) {
        return "%d:%02d".formatted(duration.toHours(), duration.toMinutesPart());
    }
}
