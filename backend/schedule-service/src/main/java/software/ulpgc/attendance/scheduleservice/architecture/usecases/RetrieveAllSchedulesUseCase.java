package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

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
