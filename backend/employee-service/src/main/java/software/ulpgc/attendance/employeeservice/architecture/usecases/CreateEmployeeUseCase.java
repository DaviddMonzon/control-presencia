package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;

public class CreateEmployeeUseCase {
    private final EmployeeStore store;

    public CreateEmployeeUseCase(EmployeeStore store) {
        this.store = store;
    }

    public synchronized void execute(Employee employee) {
        if (store.load(employee.code()).isPresent()) throw new IllegalStateException("Code already taken: " + employee.code());
        store.save(employee);
    }
}
