package software.ulpgc.attendance.employeeservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmploymentAlreadyTerminatedException;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TerminateEmploymentUseCaseTest {
    private static final LocalDate HIRED_ON = LocalDate.of(2024, 3, 1);
    private static final LocalDate DECEMBER_31 = LocalDate.of(2026, 12, 31);
    private final Employee ana = new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, Optional.empty());
    private final Employee terminatedAna = new Employee("E-001", "Ana", "Pérez", "Kitchen", HIRED_ON, Optional.of(DECEMBER_31));
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore();
    private final TerminateEmploymentUseCase useCase = new TerminateEmploymentUseCase(store);

    @Test
    void storesAndReturnsTheTerminatedEmployee() {
        store.save(ana);
        assertEquals(terminatedAna, useCase.execute("E-001", DECEMBER_31));
        assertEquals(Optional.of(terminatedAna), store.load("E-001"));
    }

    @Test
    void terminatesIgnoringCase() {
        store.save(ana);
        assertEquals(terminatedAna, useCase.execute("e-001", DECEMBER_31));
    }

    @Test
    void cannotTerminateTwiceAndKeepsTheFirstDate() {
        store.save(ana);
        useCase.execute("E-001", DECEMBER_31);
        assertThrows(EmploymentAlreadyTerminatedException.class, () -> useCase.execute("E-001", DECEMBER_31.plusDays(1)));
        assertEquals(Optional.of(terminatedAna), store.load("E-001"));
    }

    @Test
    void rejectsADateBeforeTheHiringAndKeepsTheEmployeeActive() {
        store.save(ana);
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", HIRED_ON.minusDays(1)));
        assertEquals(Optional.of(ana), store.load("E-001"));
    }

    @Test
    void unknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-001", DECEMBER_31));
    }
}
