package software.ulpgc.attendance.clockingapp.architecture.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public record Workday(Employee employee, LocalDateTime now, Optional<Clocking> openEntry, Optional<PresenceStatus> status,
                      List<ScheduledPeriod> scheduled, List<Clocking> clockings) {
    public ClockingType next() {
        return openEntry.isPresent() ? ClockingType.OUT : ClockingType.IN;
    }
}
