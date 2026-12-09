package software.ulpgc.attendance.employeeservice.architecture.ports;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeStore {
    void save(Employee employee);

    void update(Employee employee);

    Optional<Employee> load(String code);

    List<Employee> all();
}
