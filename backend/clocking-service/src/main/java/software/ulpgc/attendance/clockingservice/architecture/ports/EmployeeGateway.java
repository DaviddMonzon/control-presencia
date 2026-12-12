package software.ulpgc.attendance.clockingservice.architecture.ports;

import software.ulpgc.attendance.clockingservice.architecture.model.Employment;

import java.util.Optional;

public interface EmployeeGateway {
    Optional<Employment> employmentOf(String code);
}
