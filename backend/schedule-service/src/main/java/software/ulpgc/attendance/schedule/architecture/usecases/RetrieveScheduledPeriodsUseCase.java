package software.ulpgc.attendance.schedule.architecture.usecases;

import software.ulpgc.attendance.schedule.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;

import java.time.LocalDate;
import java.util.List;

public class RetrieveScheduledPeriodsUseCase {
    private final ScheduleStore store;

    public RetrieveScheduledPeriodsUseCase(ScheduleStore store) {
        this.store = store;
    }

    public List<ScheduledPeriod> execute(String id, LocalDate date) {
        return store.load(id).orElseThrow(() -> new ScheduleNotFoundException(id)).periodsOn(date);
    }
}
