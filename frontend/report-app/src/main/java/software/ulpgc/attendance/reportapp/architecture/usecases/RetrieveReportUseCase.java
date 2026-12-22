package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeReport;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;

public class RetrieveReportUseCase {
    private final EmployeeGateway employees;
    private final PresenceGateway presence;

    public RetrieveReportUseCase(EmployeeGateway employees, PresenceGateway presence) {
        this.employees = employees;
        this.presence = presence;
    }

    public EmployeeReport execute(String code, Period period) {
        Employee employee = employees.find(code).orElseThrow(() -> new EmployeeNotFoundException(code));
        return new EmployeeReport(employee, presence.reportOf(employee.code(), period));
    }
}
