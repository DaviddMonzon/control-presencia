package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpClockingGateway implements ClockingGateway {
    private final ServiceClient client;

    public HttpClockingGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<Clocking> clockingsBetween(String code, LocalDate from, LocalDate to) {
        return client.get(path("v1", "employees", code, "clockings"), Map.of("from", from.atStartOfDay().toString(), "to", to.atStartOfDay().toString()))
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, ClockingJson[].class)).map(ClockingJson::toClocking).toList()))
                .orElse(List.of());
    }

    @Override
    public ClockingChain chainOf(String code) {
        return client.read(found(path("v1", "employees", code, "clockings", "chain")), body -> new Gson().fromJson(body, ChainJson.class).toChain());
    }

    @Override
    public String csvOf(String code, YearMonth month) {
        return found(path("v1", "employees", code, "clockings", "months", month.toString()));
    }

    private String found(String path) {
        return client.get(path, Map.of()).orElseThrow(() -> new BackendException(path + " not found", null));
    }

    private record ClockingJson(String time, String type, String origin) {
        Clocking toClocking() {
            return new Clocking(LocalDateTime.parse(time), type.equals("IN"), origin);
        }
    }

    private record ChainJson(int clockings, boolean intact, String head, String brokenAt) {
        ClockingChain toChain() {
            return new ClockingChain(clockings, intact, head, Optional.ofNullable(brokenAt));
        }
    }
}
