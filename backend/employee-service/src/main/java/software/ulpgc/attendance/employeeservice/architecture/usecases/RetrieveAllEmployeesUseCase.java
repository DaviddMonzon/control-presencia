package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;

import java.util.List;

public class RetrieveAllEmployeesUseCase {
    private final EmployeeStore store;

    public RetrieveAllEmployeesUseCase(EmployeeStore store) {
        this.store = store;
    }

    public List<Employee> execute() {
        return store.all();
    }
}
