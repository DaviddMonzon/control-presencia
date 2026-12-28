package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.ports.HolidayStore;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.util.List;

public class RetrieveHolidaysUseCase {
    private final ScheduleStore schedules;
    private final HolidayStore holidays;

    public RetrieveHolidaysUseCase(ScheduleStore schedules, HolidayStore holidays) {
        this.schedules = schedules;
        this.holidays = holidays;
    }

    public List<Holiday> execute(String schedule) {
        if (schedules.load(schedule).isEmpty()) throw new ScheduleNotFoundException(schedule);
        return holidays.of(schedule);
    }
}
