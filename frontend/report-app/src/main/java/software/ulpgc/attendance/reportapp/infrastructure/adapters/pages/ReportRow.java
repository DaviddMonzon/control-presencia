package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record ReportRow(String day, String link, boolean selected, PresenceCells cells) {
    public static List<ReportRow> of(List<Presence> days, LocalDate selected, Query query) {
        Duration scale = Bar.scaleOf(days);
        List<List<Presence>> groups = new ArrayList<>();
        days.forEach(day -> groupFor(day, groups).add(day));
        return groups.stream().map(group -> of(group, selected, query, scale)).toList();
    }

    private static List<Presence> groupFor(Presence day, List<List<Presence>> groups) {
        if (groups.isEmpty() || !day.is(PresenceStatus.DAY_OFF) || !continues(groups.getLast().getLast(), day)) groups.add(new ArrayList<>());
        return groups.getLast();
    }

    private static boolean continues(Presence previous, Presence day) {
        return previous.is(PresenceStatus.DAY_OFF) && previous.date().plusDays(1).equals(day.date());
    }

    private static ReportRow of(List<Presence> group, LocalDate selected, Query query, Duration scale) {
        LocalDate first = group.getFirst().date();
        LocalDate last = group.getLast().date();
        return new ReportRow(first.equals(last) ? nameOf(first) : nameOf(first) + " – " + nameOf(last), query.with("day", first.toString()).toString(),
                first.equals(selected), PresenceCells.of(group.getFirst(), scale));
    }

    private static String nameOf(LocalDate date) {
        return SpanishText.capitalized(SpanishText.date(date, "EEE dd"));
    }
}
