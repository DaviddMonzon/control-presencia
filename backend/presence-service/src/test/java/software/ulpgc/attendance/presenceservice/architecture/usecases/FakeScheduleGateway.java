package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.ports.ScheduleGateway;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

record FakeScheduleGateway(Map<String, List<ScheduledPeriod>> periods) implements ScheduleGateway {
    @Override
    public List<ScheduledPeriod> periodsBetween(String id, LocalDateTime from, LocalDateTime to) {
        return periods.getOrDefault(id, List.of()).stream()
                .filter(period -> !period.start().isBefore(from) && period.start().isBefore(to)).toList();
    }
}
