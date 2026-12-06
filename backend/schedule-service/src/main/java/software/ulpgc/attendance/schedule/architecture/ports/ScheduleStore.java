package software.ulpgc.attendance.schedule.architecture.ports;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;

import java.util.Map;
import java.util.Optional;

public interface ScheduleStore {
    void save(String id, Schedule schedule);

    Optional<Schedule> load(String id);

    Map<String, Schedule> all();
}
