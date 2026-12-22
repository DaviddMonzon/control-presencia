package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public class RetrieveCurrentSchedulesUseCase {
    private final ScheduleGateway schedules;
    private final AssignmentGateway assignments;

    public RetrieveCurrentSchedulesUseCase(ScheduleGateway schedules, AssignmentGateway assignments) {
        this.schedules = schedules;
        this.assignments = assignments;
    }

    public Map<String, CurrentSchedule> execute(List<Employee> employees, LocalDate date) {
        Map<String, String> names = schedules.all().stream().collect(toMap(RegisteredSchedule::id, RegisteredSchedule::name));
        return employees.stream().filter(employee -> employee.isActiveOn(date)).map(Employee::code)
                .flatMap(code -> assignments.applicableTo(code, date).filter(assignment -> names.containsKey(assignment.scheduleId()))
                        .map(assignment -> Map.entry(code, new CurrentSchedule(names.get(assignment.scheduleId()), assignment))).stream())
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first));
    }
}
