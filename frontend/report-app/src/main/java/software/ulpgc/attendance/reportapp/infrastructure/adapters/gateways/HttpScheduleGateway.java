package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.reportapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;
import static software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpScheduleGateway implements ScheduleGateway {
    private final ServiceClient assignments;
    private final ServiceClient schedules;

    public HttpScheduleGateway(ServiceClient assignments, ServiceClient schedules) {
        this.assignments = assignments;
        this.schedules = schedules;
    }

    @Override
    public Map<String, String> namesOf(List<String> codes, LocalDate date) {
        Map<String, String> names = names();
        return codes.stream().distinct().collect(toMap(code -> code, code -> scheduleOf(code, date).map(names::get).orElse("")));
    }

    private Optional<String> scheduleOf(String code, LocalDate date) {
        return assignments.get(path("v1", "employees", code, "assignments", "applicable"), Map.of("date", date.toString()))
                .map(json -> assignments.read(json, body -> new Gson().fromJson(body, AssignmentJson.class).scheduleId()));
    }

    private Map<String, String> names() {
        return schedules.get("/v1/schedules", Map.of())
                .map(json -> schedules.read(json, body -> Arrays.stream(new Gson().fromJson(body, ScheduleJson[].class)).collect(toMap(ScheduleJson::id, ScheduleJson::name))))
                .orElse(Map.of());
    }

    private record AssignmentJson(String scheduleId) {
    }

    private record ScheduleJson(String id, String name) {
    }
}
