package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;

public class CreateEmployeeUseCase {
    private final EmployeeGateway employees;

    public CreateEmployeeUseCase(EmployeeGateway employees) {
        this.employees = employees;
    }

    public void execute(Employee employee) {
        employees.create(employee);
    }
}
