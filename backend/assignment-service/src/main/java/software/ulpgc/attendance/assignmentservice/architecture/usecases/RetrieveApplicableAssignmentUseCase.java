package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;

public class RetrieveApplicableAssignmentUseCase {
    private final AssignmentStore store;
    private final EmployeeGateway employees;

    public RetrieveApplicableAssignmentUseCase(AssignmentStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public Map.Entry<String, Assignment> execute(String code, LocalDate date) {
        List<Map.Entry<String, Assignment>> assignments = Stream.<Assignee>of(new Employee(code), departmentOf(code))
                .flatMap(this::latestStartFirst).toList();
        if (assignments.isEmpty()) throw new ScheduleNotAssignedException(code);
        return assignments.stream().filter(entry -> entry.getValue().covers(date)).findFirst()
                .orElseThrow(() -> new DateOutsideAssignmentException(code, date));
    }

    private Department departmentOf(String code) {
        return new Department(employees.employmentOf(code).map(Employment::department).orElseThrow(() -> new EmployeeNotFoundException(code)));
    }

    private Stream<Map.Entry<String, Assignment>> latestStartFirst(Assignee assignee) {
        return store.all().entrySet().stream().filter(entry -> entry.getValue().isFor(assignee)).toList().reversed().stream()
                .sorted(comparing((Map.Entry<String, Assignment> entry) -> entry.getValue().start()).reversed());
    }
}
