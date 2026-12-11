package software.ulpgc.attendance.assignmentservice.architecture.ports;

import java.util.Optional;

public interface EmployeeGateway {
    Optional<String> departmentOf(String code);
}
