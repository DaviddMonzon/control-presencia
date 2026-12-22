package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpScheduleGateway implements ScheduleGateway {
    private final ServiceClient assignments;
    private final ServiceClient schedules;

    public HttpScheduleGateway(ServiceClient assignments, ServiceClient schedules) {
        this.assignments = assignments;
        this.schedules = schedules;
    }

    @Override
    public List<ScheduledPeriod> periodsOf(String code, LocalDate from, LocalDate to) {
        return from.datesUntil(to).flatMap(date -> periodsOn(code, date).stream()).toList();
    }

    private List<ScheduledPeriod> periodsOn(String code, LocalDate date) {
        return scheduleOf(code, date).flatMap(id -> schedules.get(path("v1", "schedules", id, "periods"),
                        Map.of("from", date.atStartOfDay().toString(), "to", date.plusDays(1).atStartOfDay().toString())))
                .map(this::periodsIn).orElse(List.of()).stream().filter(period -> period.startsOn(date)).toList();
    }

    private Optional<String> scheduleOf(String code, LocalDate date) {
        return assignments.get(path("v1", "employees", code, "assignments", "applicable"), Map.of("date", date.toString()))
                .map(json -> assignments.read(json, body -> new Gson().fromJson(body, AssignmentJson.class).scheduleId()));
    }

    private List<ScheduledPeriod> periodsIn(String json) {
        return schedules.read(json, body -> Arrays.stream(new Gson().fromJson(body, PeriodJson[].class)).map(PeriodJson::toPeriod).toList());
    }

    private record AssignmentJson(String scheduleId) {
    }

    private record PeriodJson(String start, String end) {
        ScheduledPeriod toPeriod() {
            return new ScheduledPeriod(LocalDateTime.parse(start), LocalDateTime.parse(end));
        }
    }
}
