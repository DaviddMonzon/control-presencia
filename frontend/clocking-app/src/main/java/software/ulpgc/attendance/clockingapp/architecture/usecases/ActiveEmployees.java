package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.ports.EmployeeGateway;

import java.time.LocalDate;

public class ActiveEmployees {
    private final EmployeeGateway employees;

    public ActiveEmployees(EmployeeGateway employees) {
        this.employees = employees;
    }

    public Employee find(String code, LocalDate today) {
        Employee employee = employees.find(code).orElseThrow(() -> new EmployeeNotFoundException(code));
        if (!employee.isActiveOn(today) && !employee.isActiveOn(today.minusDays(1))) throw new ClockingNotAllowedException(code);
        return employee;
    }
}
