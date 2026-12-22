package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpPresenceGateway implements PresenceGateway {
    private final ServiceClient client;

    public HttpPresenceGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public PresenceStatus statusOf(String code, LocalDate date) {
        return client.get(path("v1", "employees", code, "presence"), Map.of("date", date.toString()))
                .map(json -> client.read(json, body -> new Gson().fromJson(body, PresenceJson.class).toStatus()))
                .orElse(PresenceStatus.UNASSIGNED);
    }

    private record PresenceJson(String status, List<IncidentJson> incidents) {
        PresenceStatus toStatus() {
            PresenceStatus found = PresenceStatus.valueOf(status);
            return found == PresenceStatus.INCIDENT ? incidents.getLast().toStatus() : found;
        }
    }

    private record IncidentJson(String type) {
        PresenceStatus toStatus() {
            return switch (type) {
                case "UNSCHEDULED_WORK" -> PresenceStatus.OUT_OF_SCHEDULE;
                case "EARLY_DEPARTURE" -> PresenceStatus.EARLY_DEPARTURE;
                case "OVERTIME" -> PresenceStatus.OVERTIME;
                default -> PresenceStatus.INCIDENT;
            };
        }
    }
}
