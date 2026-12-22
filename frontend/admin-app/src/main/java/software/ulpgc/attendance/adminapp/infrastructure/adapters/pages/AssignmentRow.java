package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.EmployeeFilter;

import java.util.Map;

public record AssignmentRow(String assignee, String code, String schedule, String scheduleLink, String start, String end) {
    public static AssignmentRow of(Assignment assignment, Holders holders, Map<String, String> schedules) {
        String code = assignment.assignee() instanceof Assignee.Person person ? person.code() : "";
        return new AssignmentRow(holders.of(assignment.assignee()), code, schedules.getOrDefault(assignment.scheduleId(), "—"), "/schedules/" + assignment.scheduleId(),
                SpanishText.date(assignment.start()), assignment.end().map(SpanishText::date).orElse("—"));
    }

    public boolean contains(String text) {
        return EmployeeFilter.simplified(String.join(" ", assignee, code, schedule)).contains(EmployeeFilter.simplified(text));
    }
}
