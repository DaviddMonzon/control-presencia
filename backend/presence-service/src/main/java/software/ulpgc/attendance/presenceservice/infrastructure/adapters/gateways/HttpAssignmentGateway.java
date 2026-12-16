package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.presenceservice.architecture.ports.AssignmentGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpAssignmentGateway implements AssignmentGateway {
    private final ServiceClient client;

    public HttpAssignmentGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Assignment");
    }

    @Override
    public Optional<String> scheduleOf(String code, LocalDate date) {
        return client.get(path("employees", code, "assignments", "applicable"), Map.of("date", date.toString()))
                .map(json -> client.read(json, body -> new Gson().fromJson(body, AssignmentJson.class).scheduleId()));
    }

    private record AssignmentJson(String scheduleId) {
    }
}
