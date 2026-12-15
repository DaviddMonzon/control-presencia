package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public class RetrieveAssignmentHistoryUseCase {
    private final AssignmentStore store;
    private final EmployeeGateway employees;

    public RetrieveAssignmentHistoryUseCase(AssignmentStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public Map<String, Assignment> execute(Assignee assignee) {
        if (assignee instanceof Employee(String code) && employees.departmentOf(code).isEmpty())
            throw new EmployeeNotFoundException(code);
        return store.all().entrySet().stream()
                .filter(entry -> entry.getValue().isFor(assignee))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, LinkedHashMap::new));
    }
}
