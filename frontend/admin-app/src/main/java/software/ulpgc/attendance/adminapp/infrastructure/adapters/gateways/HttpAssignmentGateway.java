package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpAssignmentGateway implements AssignmentGateway {
    private final ServiceClient client;

    public HttpAssignmentGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<Assignment> all() {
        return client.get("/v1/assignments", Map.of())
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, AssignmentJson[].class)).map(AssignmentJson::toAssignment).toList()))
                .orElse(List.of());
    }

    @Override
    public void create(Assignment assignment) {
        Refusals.translate(() -> client.post("/v1/assignments", new Gson().toJson(AssignmentJson.of(assignment)), Map.of()));
    }

    @Override
    public Optional<Assignment> applicableTo(String code, LocalDate date) {
        return client.get(path("v1", "employees", code, "assignments", "applicable"), Map.of("date", date.toString()))
                .map(json -> client.read(json, body -> new Gson().fromJson(body, AssignmentJson.class).toAssignment()));
    }

    private record AssignmentJson(String employee, String department, String scheduleId, String start, String end) {
        static AssignmentJson of(Assignment assignment) {
            String end = assignment.end().map(LocalDate::toString).orElse(null);
            return switch (assignment.assignee()) {
                case Assignee.Person person -> new AssignmentJson(person.code(), null, assignment.scheduleId(), assignment.start().toString(), end);
                case Assignee.Department department -> new AssignmentJson(null, department.name(), assignment.scheduleId(), assignment.start().toString(), end);
            };
        }

        Assignment toAssignment() {
            Assignee assignee = employee == null ? new Assignee.Department(department) : new Assignee.Person(employee);
            return new Assignment(assignee, scheduleId, LocalDate.parse(start), Optional.ofNullable(end).map(LocalDate::parse));
        }
    }
}
