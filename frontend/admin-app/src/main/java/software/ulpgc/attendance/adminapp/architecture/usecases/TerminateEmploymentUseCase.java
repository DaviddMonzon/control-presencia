package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;

import java.time.LocalDate;

public class TerminateEmploymentUseCase {
    private final EmployeeGateway employees;

    public TerminateEmploymentUseCase(EmployeeGateway employees) {
        this.employees = employees;
    }

    public void execute(String code, LocalDate lastDay) {
        employees.terminate(code, lastDay);
    }
}
