package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;

public class RetrieveEmployeeUseCase {
    private final EmployeeStore store;

    public RetrieveEmployeeUseCase(EmployeeStore store) {
        this.store = store;
    }

    public Employee execute(String code) {
        return store.load(code).orElseThrow(() -> new EmployeeNotFoundException(code));
    }
}
