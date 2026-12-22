package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.joining;

public class ScheduleDescription {
    public static String typeOf(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule _ -> "Continuo";
            case SplitSchedule _ -> "Partido";
            case RotatingSchedule _ -> "Rotativo";
            case OnCallSchedule _ -> "Guardia";
        };
    }

    public static String shortOf(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule s -> daysOf(s.days()) + ", un tramo";
            case SplitSchedule s -> daysOf(s.days()) + ", dos tramos";
            case RotatingSchedule s -> SpanishText.counted(s.rotation().size(), "día que se repite", "días que se repiten");
            case OnCallSchedule s -> "un día de cada " + s.every();
        };
    }

    public static String longOf(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule s -> daysOf(s.days()) + " · " + rangeOf(s.slot());
            case SplitSchedule s -> daysOf(s.days()) + " · " + rangeOf(s.first()) + " y " + rangeOf(s.second());
            case RotatingSchedule s -> s.rotation().stream().map(shift -> shift.map(found -> found.name() + " " + found.slot().start()).orElse("Libre")).collect(joining(" · "))
                    + " · se repite desde el " + SpanishText.date(s.start());
            case OnCallSchedule s -> "Un día de cada " + s.every() + " · " + rangeOf(s.slot()) + " · desde el " + SpanishText.date(s.start());
        };
    }

    private static String rangeOf(TimeSlot slot) {
        return slot.start() + " – " + slot.end();
    }

    private static String daysOf(Set<DayOfWeek> days) {
        List<DayOfWeek> sorted = days.stream().sorted().toList();
        boolean consecutive = sorted.size() > 2 && sorted.getLast().getValue() - sorted.getFirst().getValue() == sorted.size() - 1;
        return SpanishText.capitalized(consecutive ? SpanishText.day(sorted.getFirst()) + " a " + SpanishText.day(sorted.getLast())
                : sorted.stream().map(SpanishText::day).collect(joining(", ")));
    }
}
