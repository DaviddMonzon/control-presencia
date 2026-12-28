package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.joining;

public record DayTrack(String day, boolean today, boolean off, String text, List<Segment> segments) {
    public static DayTrack of(LocalDate date, LocalDate today, List<ScheduledPeriod> periods, Schedule schedule) {
        List<ScheduledPeriod> covering = periods.stream().filter(period -> period.covers(date)).toList();
        List<ScheduledPeriod> starting = covering.stream().filter(period -> period.startsOn(date)).toList();
        return new DayTrack(SpanishText.capitalized(SpanishText.date(date, "EEE d")), date.equals(today), starting.isEmpty(), textOf(starting, covering, schedule),
                covering.stream().map(period -> Segment.of(period, date, segmentTextOf(period, date, schedule))).toList());
    }

    public DayTrack onHoliday(String name) {
        return new DayTrack(day, today, off, "Festivo · " + name, segments);
    }

    private static String textOf(List<ScheduledPeriod> starting, List<ScheduledPeriod> covering, Schedule schedule) {
        if (covering.isEmpty()) return "Libre";
        if (starting.isEmpty()) return "Sale a las " + timeOf(covering.getFirst().end());
        return switch (schedule) {
            case RotatingSchedule _ -> starting.getFirst().label() + " " + timeOf(starting.getFirst().start());
            case OnCallSchedule _ -> "Guardia " + timeOf(starting.getFirst().start());
            default -> starting.stream().map(period -> shortOf(period.start()) + "–" + shortOf(period.end()).replaceFirst("^00$", "24")).collect(joining(" · ")) + " h";
        };
    }

    private static String segmentTextOf(ScheduledPeriod period, LocalDate date, Schedule schedule) {
        if (!period.startsOn(date)) return "… hasta " + timeOf(period.end());
        String times = timeOf(period.start()) + " – " + timeOf(period.end());
        return schedule instanceof RotatingSchedule ? period.label() + " " + times : times;
    }

    private static String shortOf(LocalDateTime time) {
        return time.getMinute() == 0 ? SpanishText.date(time, "HH") : timeOf(time);
    }

    private static String timeOf(LocalDateTime time) {
        return SpanishText.date(time, "HH:mm");
    }
}
