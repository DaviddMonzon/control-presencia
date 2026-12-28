package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

public class CreateHolidayUseCase {
    private final ScheduleGateway schedules;

    public CreateHolidayUseCase(ScheduleGateway schedules) {
        this.schedules = schedules;
    }

    public void execute(String schedule, Holiday holiday) {
        schedules.addHoliday(schedule, holiday);
    }
}
