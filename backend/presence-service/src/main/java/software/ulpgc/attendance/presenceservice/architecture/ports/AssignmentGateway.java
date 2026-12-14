package software.ulpgc.attendance.presenceservice.architecture.ports;

import java.time.LocalDate;
import java.util.Optional;

public interface AssignmentGateway {
    Optional<String> scheduleOf(String code, LocalDate date);
}
