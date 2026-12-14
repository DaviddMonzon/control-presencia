package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.ports.AssignmentGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

record FakeAssignmentGateway(Map<String, String> schedules) implements AssignmentGateway {
    @Override
    public Optional<String> scheduleOf(String code, LocalDate date) {
        return Optional.ofNullable(schedules.get(code));
    }
}
