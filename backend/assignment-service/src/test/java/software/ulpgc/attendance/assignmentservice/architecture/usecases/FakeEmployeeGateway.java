package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class FakeEmployeeGateway implements EmployeeGateway {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private final Map<String, Employment> employments = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public FakeEmployeeGateway() {
        employments.put("E-001", new Employment("E-001", "Kitchen", HIRED, Optional.empty()));
        employments.put("E-002", new Employment("E-002", "Kitchen", HIRED, Optional.empty()));
        employments.put("E-003", new Employment("E-003", "Nursing", HIRED, Optional.of(LocalDate.of(2025, 12, 31))));
    }

    @Override
    public Optional<Employment> employmentOf(String code) {
        return Optional.ofNullable(employments.get(code));
    }

    @Override
    public Optional<Department> departmentNamed(String name) {
        return employments.values().stream().map(Employment::department).filter(name::equalsIgnoreCase).findFirst().map(Department::new);
    }
}
