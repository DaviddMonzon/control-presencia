package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Employment;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class FakeEmployeeGateway implements EmployeeGateway {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private final Map<String, Employment> employments = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public FakeEmployeeGateway() {
        employments.put("E-001", new Employment("E-001", HIRED, Optional.empty()));
        employments.put("E-002", new Employment("E-002", HIRED, Optional.empty()));
        employments.put("E-003", new Employment("E-003", HIRED, Optional.of(LocalDate.of(2025, 12, 31))));
    }

    @Override
    public Optional<Employment> employmentOf(String code) {
        return Optional.ofNullable(employments.get(code));
    }
}
