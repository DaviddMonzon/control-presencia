package software.ulpgc.attendance.schedule.architecture.usecases;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;

import java.util.UUID;

public class CreateScheduleUseCase {
    private final ScheduleStore store;

    public CreateScheduleUseCase(ScheduleStore store) {
        this.store = store;
    }

    public synchronized String execute(Schedule schedule) {
        String id = UUID.randomUUID().toString();
        store.save(id, schedule);
        return id;
    }
}
