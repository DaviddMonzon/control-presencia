package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class RetrieveSchedulesInUseUseCase {
    private final ScheduleGateway schedules;
    private final AssignmentGateway assignments;

    public RetrieveSchedulesInUseUseCase(ScheduleGateway schedules, AssignmentGateway assignments) {
        this.schedules = schedules;
        this.assignments = assignments;
    }

    public List<ScheduleUse> execute(LocalDate from, LocalDate to, LocalDate today) {
        List<Assignment> active = activeOn(today);
        return schedules.all().stream().sorted(Comparator.comparing(RegisteredSchedule::name)).map(schedule -> useOf(schedule, from, to, active)).toList();
    }

    public ScheduleUse execute(String id, LocalDate from, LocalDate to, LocalDate today) {
        return schedules.all().stream().filter(schedule -> schedule.id().equals(id)).findFirst()
                .map(schedule -> useOf(schedule, from, to, activeOn(today))).orElseThrow(() -> new ScheduleNotFoundException(id));
    }

    private List<Assignment> activeOn(LocalDate today) {
        return assignments.all().stream().filter(assignment -> assignment.isActiveOn(today)).toList();
    }

    private ScheduleUse useOf(RegisteredSchedule schedule, LocalDate from, LocalDate to, List<Assignment> active) {
        return new ScheduleUse(schedule, schedules.periodsOf(schedule.id(), from, to.plusDays(1)), active.stream().filter(assignment -> assignment.isOf(schedule)).toList());
    }
}
