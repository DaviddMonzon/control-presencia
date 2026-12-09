package software.ulpgc.attendance.employeeservice.infrastructure;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;
import software.ulpgc.attendance.employeeservice.architecture.usecases.CreateEmployeeUseCase;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class SampleEmployees {
    private static final List<Employee> SAMPLES = List.of(
            employee("E-001", "Ana", "Pérez", "Administration", LocalDate.of(2023, 2, 1), null),
            employee("E-002", "Luis", "Santana", "Kitchen", LocalDate.of(2024, 5, 6), null),
            employee("E-003", "Carmen", "Rivero", "Nursing", LocalDate.of(2025, 1, 7), null),
            employee("E-004", "Jorge", "Medina", "Emergency", LocalDate.of(2025, 3, 3), null),
            employee("E-005", "Elena", "Cabrera", "Kitchen", LocalDate.of(2024, 5, 6), LocalDate.of(2026, 10, 31)));

    public void addTo(EmployeeStore store) {
        if (!store.all().isEmpty()) return;
        CreateEmployeeUseCase useCase = new CreateEmployeeUseCase(store);
        SAMPLES.forEach(useCase::execute);
    }

    private static Employee employee(String code, String firstName, String lastName, String department,
                                     LocalDate hiredOn, LocalDate leftOn) {
        return new Employee(code, firstName, lastName, department, hiredOn, Optional.ofNullable(leftOn));
    }
}
