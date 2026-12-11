package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class FakeEmployeeGateway implements EmployeeGateway {
    private final Map<String, String> departments = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public FakeEmployeeGateway() {
        departments.putAll(Map.of("E-001", "Kitchen", "E-002", "Kitchen", "E-003", "Nursing"));
    }

    @Override
    public Optional<String> departmentOf(String code) {
        return Optional.ofNullable(departments.get(code));
    }
}
