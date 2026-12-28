package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.ports.HolidayStore;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

public class CreateHolidayUseCase {
    private final ScheduleStore schedules;
    private final HolidayStore holidays;

    public CreateHolidayUseCase(ScheduleStore schedules, HolidayStore holidays) {
        this.schedules = schedules;
        this.holidays = holidays;
    }

    public void execute(String schedule, Holiday holiday) {
        if (schedules.load(schedule).isEmpty()) throw new ScheduleNotFoundException(schedule);
        holidays.save(schedule, holiday);
    }
}
