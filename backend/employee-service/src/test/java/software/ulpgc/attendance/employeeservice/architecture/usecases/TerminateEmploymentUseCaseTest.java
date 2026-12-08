package software.ulpgc.attendance.employeeservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TerminateEmploymentUseCaseTest {
    private static final LocalDate DECEMBER_31 = LocalDate.of(2026, 12, 31);
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", LocalDate.of(2024, 3, 1), Optional.empty());
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore();
    private final TerminateEmploymentUseCase useCase = new TerminateEmploymentUseCase(store);

    @Test
    void storesTheLeavingDate() {
        store.save(ana);
        useCase.execute("E-001", DECEMBER_31);
        assertEquals(Optional.of(DECEMBER_31), store.load("E-001").orElseThrow().leftOn());
    }

    @Test
    void returnsTheTerminatedEmployee() {
        store.save(ana);
        assertEquals(store.load("E-001").map(employee -> employee.terminatedOn(DECEMBER_31)).orElseThrow(), useCase.execute("e-001", DECEMBER_31));
    }

    @Test
    void cannotTerminateTwice() {
        store.save(ana);
        useCase.execute("E-001", DECEMBER_31);
        assertThrows(IllegalStateException.class, () -> useCase.execute("E-001", DECEMBER_31));
    }

    @Test
    void unknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-001", DECEMBER_31));
    }
}
