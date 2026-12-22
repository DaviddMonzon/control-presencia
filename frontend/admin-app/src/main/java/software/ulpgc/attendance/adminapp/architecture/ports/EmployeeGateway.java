package software.ulpgc.attendance.adminapp.architecture.ports;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeGateway {
    List<Employee> all();

    void create(Employee employee);

    void terminate(String code, LocalDate lastDay);
}
