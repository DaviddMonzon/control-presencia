package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.util.Map;
import java.util.Optional;

public class FakeEmployeeGateway implements EmployeeGateway {
    private static final Map<String, String> DEPARTMENTS = Map.of("E-001", "Kitchen", "E-002", "Kitchen", "E-003", "Nursing");

    @Override
    public Optional<String> departmentOf(String code) {
        return Optional.ofNullable(DEPARTMENTS.get(code));
    }
}
