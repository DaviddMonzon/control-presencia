package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;
import static software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpPresenceGateway implements PresenceGateway {
    private final ServiceClient client;

    public HttpPresenceGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public Map<String, Presence> on(LocalDate date) {
        return answerOf("/v1/presence", Map.of("date", date.toString()), body -> converted(new Gson().fromJson(body, Presences.class), PresenceJson::toPresence));
    }

    @Override
    public PresenceReport reportOf(String code, Period period) {
        return answerOf(path("v1", "employees", code, "report"), queryOf(period), body -> new Gson().fromJson(body, ReportJson.class).toReport());
    }

    @Override
    public Map<String, List<Incident>> incidentsIn(Period period) {
        return answerOf("/v1/incidents", queryOf(period), body -> converted(new Gson().fromJson(body, Incidents.class), IncidentJson::all));
    }

    private <T> T answerOf(String path, Map<String, String> query, Function<String, T> parser) {
        return client.read(client.get(path, query).orElseThrow(() -> new BackendException(path + " not found", null)), parser);
    }

    private static Map<String, String> queryOf(Period period) {
        return Map.of("from", period.from().toString(), "to", period.to().toString());
    }

    private static <J, T> Map<String, T> converted(Map<String, J> json, Function<J, T> conversion) {
        return json.entrySet().stream().collect(toMap(Map.Entry::getKey, entry -> conversion.apply(entry.getValue())));
    }

    private static class Presences extends HashMap<String, PresenceJson> {
    }

    private static class Incidents extends HashMap<String, List<IncidentJson>> {
    }

    private record ReportJson(String scheduled, String worked, String overtime, String deviation, List<PresenceJson> days) {
        PresenceReport toReport() {
            return new PresenceReport(Duration.parse(scheduled), Duration.parse(worked), Duration.parse(overtime), Duration.parse(deviation),
                    days.stream().map(PresenceJson::toPresence).toList());
        }
    }
}
