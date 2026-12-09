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
        Employee ana = employee("E-001", "Ana");
        useCase.execute(ana);
        assertEquals(Optional.of(ana), store.load("E-001"));
    }

    @Test
    void rejectsATakenCodeAndKeepsTheOriginal() {
        Employee ana = employee("E-001", "Ana");
        useCase.execute(ana);
        assertThrows(EmployeeAlreadyExistsException.class, () -> useCase.execute(employee("E-001", "Luis")));
        assertEquals(Optional.of(ana), store.load("E-001"));
    }

    @Test
    void rejectsATakenCodeWithDifferentCase() {
        useCase.execute(employee("E-001", "Ana"));
        assertThrows(EmployeeAlreadyExistsException.class, () -> useCase.execute(employee("e-001", "Luis")));
    }

    private static Employee employee(String code, String firstName) {
        return new Employee(code, firstName, "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    }
}
