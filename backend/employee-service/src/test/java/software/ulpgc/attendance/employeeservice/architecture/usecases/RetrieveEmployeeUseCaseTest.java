package software.ulpgc.attendance.employeeservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveEmployeeUseCaseTest {
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore();
    private final RetrieveEmployeeUseCase useCase = new RetrieveEmployeeUseCase(store);

    @Test
    void retrievesAStoredEmployee() {
        store.save(ana);
        assertEquals(ana, useCase.execute("E-001"));
    }

    @Test
    void retrievesIgnoringCase() {
        store.save(ana);
        assertEquals(ana, useCase.execute("e-001"));
    }

    @Test
    void unknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-001"));
    }
}
