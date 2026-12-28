package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

public class CreateScheduleUseCase {
    private final ScheduleGateway schedules;

    public CreateScheduleUseCase(ScheduleGateway schedules) {
        this.schedules = schedules;
    }

    public void execute(Schedule schedule) {
        schedules.create(schedule);
    }
}
