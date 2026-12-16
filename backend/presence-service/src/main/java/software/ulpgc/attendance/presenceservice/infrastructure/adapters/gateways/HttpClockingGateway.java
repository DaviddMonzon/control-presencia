package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.ClockingType;
import software.ulpgc.attendance.presenceservice.architecture.ports.ClockingGateway;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpClockingGateway implements ClockingGateway {
    private final ServiceClient client;

    public HttpClockingGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Clocking");
    }

    @Override
    public List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to) {
        return client.get(path("employees", code, "clockings"), Map.of("from", from.toString(), "to", to.toString()))
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, ClockingJson[].class)).map(ClockingJson::toClocking).toList()))
                .orElse(List.of());
    }

    private record ClockingJson(String time, String type) {
        Clocking toClocking() {
            return new Clocking(LocalDateTime.parse(time), ClockingType.valueOf(type));
        }
    }
}
