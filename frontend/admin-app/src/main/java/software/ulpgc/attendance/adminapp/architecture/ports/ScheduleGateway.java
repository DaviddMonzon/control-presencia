package software.ulpgc.attendance.adminapp.architecture.ports;

import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleGateway {
    List<RegisteredSchedule> all();

    void create(Schedule schedule);

    List<ScheduledPeriod> periodsOf(String id, LocalDate from, LocalDate to);

    void addHoliday(String id, Holiday holiday);

    List<Holiday> holidaysOf(String id);
}
