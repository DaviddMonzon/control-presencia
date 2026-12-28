package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.joining;

public record WorkdayPage(String code, String name, String department, String time, String status, String detail, String notice,
                          String type, boolean entry, List<DayEvent> events) {
    public static WorkdayPage of(Workday workday, String notice) {
        Employee employee = workday.employee();
        return new WorkdayPage(employee.code(), employee.name(), employee.department(), SpanishTime.time(workday.now()),
                workday.status().filter(status -> status != PresenceStatus.UNASSIGNED).map(workday.openEntry().isPresent() ? StatusText::afterClocking : StatusText::beforeEntry).orElse(""), detailOf(workday), notice,
                workday.next().name(), workday.next() == ClockingType.IN, DayEvent.of(workday));
    }

    private static String detailOf(Workday workday) {
        return workday.openEntry().map(entry -> insideSince(entry, workday.now())).orElseGet(() -> scheduleOf(workday));
    }

    private static String insideSince(Clocking entry, LocalDateTime now) {
        return "Dentro desde las " + SpanishTime.time(entry.time()) + " · Llevas " + SpanishTime.elapsed(Duration.between(entry.time(), now));
    }

    private static String scheduleOf(Workday workday) {
        if (workday.status().equals(Optional.of(PresenceStatus.UNASSIGNED))) return "Hoy no tienes horario asignado.";
        if (workday.scheduled().isEmpty()) return "";
        return "Tu horario de hoy: " + workday.scheduled().stream()
                .map(period -> SpanishTime.time(period.start()) + " – " + SpanishTime.time(period.end())).collect(joining(" y "));
    }
}
