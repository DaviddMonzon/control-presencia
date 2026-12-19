package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.util.UUID;

public class CreateScheduleUseCase {
    private final ScheduleStore store;

    public CreateScheduleUseCase(ScheduleStore store) {
        this.store = store;
    }

    public synchronized String execute(Schedule schedule) {
        if (isTaken(schedule.name())) throw new ScheduleAlreadyExistsException(schedule.name());
        String id = UUID.randomUUID().toString();
        store.save(id, schedule);
        return id;
    }

    private boolean isTaken(String name) {
        return store.all().values().stream().anyMatch(schedule -> schedule.name().equalsIgnoreCase(name));
    }
}
