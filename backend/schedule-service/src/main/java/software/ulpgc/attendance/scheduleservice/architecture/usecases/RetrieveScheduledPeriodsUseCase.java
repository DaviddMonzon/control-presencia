package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class RetrieveScheduledPeriodsUseCase {
    private static final Duration MAX_RANGE = Duration.ofDays(31);
    private final ScheduleStore store;

    public RetrieveScheduledPeriodsUseCase(ScheduleStore store) {
        this.store = store;
    }

    public List<ScheduledPeriod> execute(String id, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && Duration.between(from, to).compareTo(MAX_RANGE) > 0)
            throw new IllegalArgumentException("Range longer than " + MAX_RANGE.toDays() + " days");
        return store.load(id).orElseThrow(() -> new ScheduleNotFoundException(id)).periodsBetween(from, to);
    }
}
