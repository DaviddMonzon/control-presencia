package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpScheduleGateway implements ScheduleGateway {
    private final ServiceClient client;

    public HttpScheduleGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<RegisteredSchedule> all() {
        return client.get("/v1/schedules", Map.of())
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, ScheduleJson[].class)).map(ScheduleJson::toSchedule).toList()))
                .orElse(List.of());
    }

    @Override
    public void create(Schedule schedule) {
        Refusals.translate(() -> client.post("/v1/schedules", new Gson().toJson(ScheduleJson.of(schedule)), Map.of()));
    }

    @Override
    public List<ScheduledPeriod> periodsOf(String id, LocalDate from, LocalDate to) {
        return client.get(path("v1", "schedules", id, "periods"), Map.of("from", from.atStartOfDay().toString(), "to", to.atStartOfDay().toString()))
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, PeriodJson[].class)).map(PeriodJson::toPeriod).toList()))
                .orElse(List.of());
    }

    private record PeriodJson(String label, String start, String end) {
        ScheduledPeriod toPeriod() {
            return new ScheduledPeriod(label, LocalDateTime.parse(start), LocalDateTime.parse(end));
        }
    }
}
