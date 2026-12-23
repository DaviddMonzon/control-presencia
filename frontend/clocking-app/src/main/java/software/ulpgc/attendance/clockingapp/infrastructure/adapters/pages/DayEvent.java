package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public record DayEvent(String time, String label, boolean planned) {
    public static List<DayEvent> of(Workday workday) {
        return Stream.of(registered(workday), plannedStart(workday), plannedEnd(workday)).flatMap(events -> events).toList();
    }

    private static Stream<DayEvent> registered(Workday workday) {
        return workday.clockings().stream().map(clocking -> new DayEvent(SpanishTime.time(clocking.time()), clocking.isIn() ? "Entrada" : "Salida", false));
    }

    private static Stream<DayEvent> plannedStart(Workday workday) {
        return workday.scheduled().stream().map(ScheduledPeriod::start).min(Comparator.naturalOrder())
                .filter(start -> workday.clockings().stream().noneMatch(clocking -> clocking.isIn() || clocking.time().isAfter(start))).map(start -> new DayEvent(SpanishTime.time(start), "Inicio previsto", true)).stream();
    }

    private static Stream<DayEvent> plannedEnd(Workday workday) {
        return workday.scheduled().stream().map(ScheduledPeriod::end).max(Comparator.naturalOrder())
                .filter(workday.now()::isBefore).map(end -> new DayEvent(SpanishTime.time(end), "Fin previsto", true)).stream();
    }
}
