package software.ulpgc.attendance.presenceservice.architecture.ports;

import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScheduleGateway {
    Optional<List<ScheduledPeriod>> periodsBetween(String id, LocalDateTime from, LocalDateTime to);
}
