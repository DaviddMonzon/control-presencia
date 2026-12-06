package software.ulpgc.attendance.schedule.architecture.usecases;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;

public class RetrieveScheduleUseCase {
    private final ScheduleStore store;

    public RetrieveScheduleUseCase(ScheduleStore store) {
        this.store = store;
    }

    public Schedule execute(String id) {
        return store.load(id).orElseThrow(() -> new ScheduleNotFoundException(id));
    }
}
