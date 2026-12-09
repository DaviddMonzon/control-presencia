package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;

import java.time.LocalDate;

public class TerminateEmploymentUseCase {
    private final EmployeeStore store;

    public TerminateEmploymentUseCase(EmployeeStore store) {
        this.store = store;
    }

    public synchronized Employee execute(String code, LocalDate date) {
        Employee terminated = store.load(code).orElseThrow(() -> new EmployeeNotFoundException(code)).terminatedOn(date);
        store.update(terminated);
        return terminated;
    }
}
