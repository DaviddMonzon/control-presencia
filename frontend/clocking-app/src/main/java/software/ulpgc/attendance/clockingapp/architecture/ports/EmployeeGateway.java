package software.ulpgc.attendance.clockingapp.architecture.ports;

import software.ulpgc.attendance.clockingapp.architecture.model.Employee;

import java.util.Optional;

public interface EmployeeGateway {
    Optional<Employee> find(String code);
}
