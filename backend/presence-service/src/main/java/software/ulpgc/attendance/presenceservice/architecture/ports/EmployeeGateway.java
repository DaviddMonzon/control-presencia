package software.ulpgc.attendance.presenceservice.architecture.ports;

import software.ulpgc.attendance.presenceservice.architecture.model.Employment;

import java.util.List;
import java.util.Optional;

public interface EmployeeGateway {
    Optional<Employment> employmentOf(String code);

    List<String> codes();
}
