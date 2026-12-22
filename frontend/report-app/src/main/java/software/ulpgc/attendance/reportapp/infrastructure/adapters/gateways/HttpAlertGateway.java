package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.ports.AlertGateway;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpAlertGateway implements AlertGateway {
    private final ServiceClient client;

    public HttpAlertGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<Alert> all() {
        return client.get("/v1/alerts", Map.of())
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, AlertJson[].class)).map(AlertJson::toAlert).toList()))
                .orElse(List.of());
    }

    @Override
    public void dismiss(String id) {
        try {
            client.delete(path("v1", "alerts", id));
        } catch (RequestRejectedException e) {
            if (!e.isAbout("Alert not found")) throw e;
        }
    }

    private record AlertJson(String id, String employee, String type, String time) {
        Alert toAlert() {
            return new Alert(id, employee, new IncidentJson(type, time).toIncident());
        }
    }
}
