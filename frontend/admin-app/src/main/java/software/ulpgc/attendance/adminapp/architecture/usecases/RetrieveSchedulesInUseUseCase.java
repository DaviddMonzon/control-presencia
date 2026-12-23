package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.ActiveAssignments;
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
        ActiveAssignments active = activeOn(today);
        return schedules.all().stream().sorted(Comparator.comparing(RegisteredSchedule::name)).map(schedule -> useOf(schedule, from, to, active)).toList();
    }

    public ScheduleUse execute(String id, LocalDate from, LocalDate to, LocalDate today) {
        return schedules.all().stream().filter(schedule -> schedule.id().equals(id)).findFirst()
                .map(schedule -> useOf(schedule, from, to, activeOn(today))).orElseThrow(() -> new ScheduleNotFoundException(id));
    }

    private ActiveAssignments activeOn(LocalDate today) {
        return new ActiveAssignments(assignments.all().stream().filter(assignment -> assignment.isActiveOn(today)).toList());
    }

    private ScheduleUse useOf(RegisteredSchedule schedule, LocalDate from, LocalDate to, ActiveAssignments active) {
        return new ScheduleUse(schedule, schedules.periodsOf(schedule.id(), from, to.plusDays(1)), active);
    }
}
