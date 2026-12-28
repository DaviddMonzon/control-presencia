package software.ulpgc.attendance.scheduleservice.architecture.ports;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;

import java.util.List;

public interface HolidayStore {
    void save(String schedule, Holiday holiday);

    List<Holiday> of(String schedule);
}
