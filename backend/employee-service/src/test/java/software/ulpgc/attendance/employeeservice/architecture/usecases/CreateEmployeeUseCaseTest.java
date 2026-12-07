package software.ulpgc.attendance.employeeservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateEmployeeUseCaseTest {
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore();
    private final CreateEmployeeUseCase useCase = new CreateEmployeeUseCase(store);

    @Test
    void storesTheEmployee() {
        Employee ana = employeeCoded("E-001");
        useCase.execute(ana);
        assertEquals(Optional.of(ana), store.load("E-001"));
    }

    @Test
    void rejectsATakenCode() {
        useCase.execute(employeeCoded("E-001"));
        assertThrows(IllegalStateException.class, () -> useCase.execute(employeeCoded("E-001")));
    }

    @Test
    void rejectsATakenCodeWithDifferentCase() {
        useCase.execute(employeeCoded("E-001"));
        assertThrows(IllegalStateException.class, () -> useCase.execute(employeeCoded("e-001")));
    }

    private static Employee employeeCoded(String code) {
        return new Employee(code, "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    }
}
