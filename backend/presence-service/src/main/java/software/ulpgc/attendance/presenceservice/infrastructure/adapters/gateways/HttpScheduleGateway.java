package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.ports.ScheduleGateway;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpScheduleGateway implements ScheduleGateway {
    private final ServiceClient client;

    public HttpScheduleGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Schedule");
    }

    @Override
    public Optional<List<ScheduledPeriod>> periodsBetween(String id, LocalDateTime from, LocalDateTime to) {
        return client.get(path("schedules", id, "periods"), Map.of("from", from.toString(), "to", to.toString()))
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, PeriodJson[].class)).map(PeriodJson::toPeriod).toList()));
    }

    private record PeriodJson(String start, String end, boolean onCall) {
        ScheduledPeriod toPeriod() {
            return new ScheduledPeriod(LocalDateTime.parse(start), LocalDateTime.parse(end), onCall);
        }
    }
}
