package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateEmployeeUseCaseTest {
    @Test
    void createsTheEmployee() {
        FakeBackend backend = new FakeBackend();
        Employee employee = new Employee("0104", "Nora", "Báez", "Oficina", LocalDate.of(2026, 12, 1), Optional.empty());
        new CreateEmployeeUseCase(backend.employeeGateway()).execute(employee);
        assertEquals(employee, backend.employees.getLast());
    }
}
