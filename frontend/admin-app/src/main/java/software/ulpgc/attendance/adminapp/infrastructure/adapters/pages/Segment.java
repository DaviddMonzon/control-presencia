package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Locale;

public record Segment(String left, String width, boolean carried, String text, boolean narrow) {
    private static final double DAY = Duration.ofDays(1).toMinutes();
    private static final double NARROW = 14;

    public static Segment of(ScheduledPeriod period, LocalDate date, String text) {
        double from = Math.max(0, Duration.between(date.atStartOfDay(), period.start()).toMinutes());
        double to = Math.min(DAY, Duration.between(date.atStartOfDay(), period.end()).toMinutes());
        double width = (to - from) * 100 / DAY;
        return new Segment(percent(from * 100 / DAY), percent(width), period.start().isBefore(date.atStartOfDay()), text, width < NARROW);
    }

    private static String percent(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
