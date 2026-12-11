package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.util.Set;
import java.util.TreeSet;

public class FakeEmployeeGateway implements EmployeeGateway {
    private final Set<String> codes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public FakeEmployeeGateway() {
        codes.addAll(Set.of("E-001", "E-002"));
    }

    @Override
    public boolean exists(String code) {
        return codes.contains(code);
    }
}
