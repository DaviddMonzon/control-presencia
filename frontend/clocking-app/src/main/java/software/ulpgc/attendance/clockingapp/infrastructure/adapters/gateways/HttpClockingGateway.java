package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingAlreadyRegisteredException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingNotAllowedException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpClockingGateway implements ClockingGateway {
    private static final String TERMINAL_KEY = "Terminal-Key";
    private final ServiceClient client;
    private final String terminalKey;

    public HttpClockingGateway(ServiceClient client, String terminalKey) {
        this.client = client;
        this.terminalKey = terminalKey;
    }

    @Override
    public List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to) {
        return client.get(path("v1", "employees", code, "clockings"), Map.of("from", from.toString(), "to", to.toString()))
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, ClockingJson[].class)).map(ClockingJson::toClocking).toList()))
                .orElse(List.of());
    }

    @Override
    public void register(String code, Clocking clocking) {
        try {
            client.post("/v1/clockings", new Gson().toJson(ClockingJson.of(code, clocking)), Map.of(TERMINAL_KEY, terminalKey));
        } catch (RequestRejectedException e) {
            throw translationOf(e, code);
        }
    }

    private static RuntimeException translationOf(RequestRejectedException rejection, String code) {
        if (rejection.isAbout("Incoherent clocking")) return new ClockingAlreadyRegisteredException(code);
        if (rejection.isAbout("Employee not active")) return new ClockingNotAllowedException(code);
        return new BackendException("Clocking rejected: " + rejection.getMessage(), rejection);
    }

    private record ClockingJson(String employee, String time, String type, String origin) {
        static ClockingJson of(String code, Clocking clocking) {
            return new ClockingJson(code, clocking.time().toString(), clocking.type().name(), "TERMINAL");
        }

        Clocking toClocking() {
            return new Clocking(LocalDateTime.parse(time), ClockingType.valueOf(type));
        }
    }
}
