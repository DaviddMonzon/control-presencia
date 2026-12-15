package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

public class RetrieveScheduleUseCase {
    private final ScheduleStore store;

    public RetrieveScheduleUseCase(ScheduleStore store) {
        this.store = store;
    }

    public Schedule execute(String id) {
        return store.load(id).orElseThrow(() -> new ScheduleNotFoundException(id));
    }
}
