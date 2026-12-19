package software.ulpgc.attendance.assignmentservice.architecture.ports;

import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;

import java.util.Optional;

public interface EmployeeGateway {
    Optional<Employment> employmentOf(String code);

    Optional<Department> departmentNamed(String name);
}
