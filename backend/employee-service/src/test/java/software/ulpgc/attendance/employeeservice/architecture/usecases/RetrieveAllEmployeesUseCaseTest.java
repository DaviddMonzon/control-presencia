package software.ulpgc.attendance.employeeservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveAllEmployeesUseCaseTest {
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    private final Employee luis = new Employee("E-002", "Luis", "Santana", "Hall", LocalDate.of(2025, 9, 15), Optional.empty());
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore();
    private final RetrieveAllEmployeesUseCase useCase = new RetrieveAllEmployeesUseCase(store);

    @Test
    void retrievesNothingWhenThereAreNoEmployees() {
        assertEquals(List.of(), useCase.execute());
    }

    @Test
    void retrievesEveryStoredEmployee() {
        store.save(ana);
        store.save(luis);
        assertEquals(List.of(ana, luis), useCase.execute());
    }
}
