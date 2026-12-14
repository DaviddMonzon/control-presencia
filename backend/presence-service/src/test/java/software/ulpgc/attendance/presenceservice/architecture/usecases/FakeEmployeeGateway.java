package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Employment;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.util.List;
import java.util.Map;
import java.util.Optional;

record FakeEmployeeGateway(Map<String, Employment> employments) implements EmployeeGateway {
    @Override
    public Optional<Employment> employmentOf(String code) {
        return Optional.ofNullable(employments.get(code));
    }

    @Override
    public List<String> codes() {
        return employments.keySet().stream().sorted().toList();
    }
}
