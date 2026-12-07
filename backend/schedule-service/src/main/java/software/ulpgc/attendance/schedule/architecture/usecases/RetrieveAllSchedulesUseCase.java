package software.ulpgc.attendance.schedule.architecture.usecases;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;

import java.util.Map;

public class RetrieveAllSchedulesUseCase {
    private final ScheduleStore store;

    public RetrieveAllSchedulesUseCase(ScheduleStore store) {
        this.store = store;
    }

    public Map<String, Schedule> execute() {
        return store.all();
    }
}
