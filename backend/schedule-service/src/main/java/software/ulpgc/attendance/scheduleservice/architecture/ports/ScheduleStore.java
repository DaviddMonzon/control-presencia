package software.ulpgc.attendance.scheduleservice.architecture.ports;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;

import java.util.Map;
import java.util.Optional;

public interface ScheduleStore {
    void save(String id, Schedule schedule);

    Optional<Schedule> load(String id);

    Map<String, Schedule> all();
}
