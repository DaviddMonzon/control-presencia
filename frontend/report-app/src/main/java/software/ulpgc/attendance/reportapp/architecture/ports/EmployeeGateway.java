package software.ulpgc.attendance.reportapp.architecture.ports;

import software.ulpgc.attendance.reportapp.architecture.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeGateway {
    List<Employee> all();

    Optional<Employee> find(String code);
}
