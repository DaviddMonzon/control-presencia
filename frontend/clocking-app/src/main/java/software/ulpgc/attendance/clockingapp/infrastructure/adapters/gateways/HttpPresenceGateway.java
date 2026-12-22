package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;

import java.time.LocalDate;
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
                .map(json -> client.read(json, body -> PresenceStatus.valueOf(new Gson().fromJson(body, PresenceJson.class).status())))
                .orElse(PresenceStatus.UNASSIGNED);
    }

    private record PresenceJson(String status) {
    }
}
