package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.ports.ScheduleGateway;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

record FakeScheduleGateway(Map<String, List<ScheduledPeriod>> periods) implements ScheduleGateway {
    @Override
    public Optional<List<ScheduledPeriod>> periodsBetween(String id, LocalDateTime from, LocalDateTime to) {
        return Optional.ofNullable(periods.get(id)).map(all -> all.stream()
                .filter(period -> period.end().isAfter(from) && period.start().isBefore(to)).toList());
    }
}
