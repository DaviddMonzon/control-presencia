package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryScheduleStore implements ScheduleStore {
    private final Map<String, Schedule> schedules = new HashMap<>();

    @Override
    public void save(String id, Schedule schedule) {
        schedules.put(id, schedule);
    }

    @Override
    public Optional<Schedule> load(String id) {
        return Optional.ofNullable(schedules.get(id));
    }

    @Override
    public Map<String, Schedule> all() {
        return Map.copyOf(schedules);
    }
}
