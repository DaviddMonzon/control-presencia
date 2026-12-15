package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetrieveAssignmentHistoryUseCaseTest {
    private static final Employee ANA = new Employee("E-001");
    private static final Department KITCHEN = new Department("Kitchen");
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final RetrieveAssignmentHistoryUseCase useCase = new RetrieveAssignmentHistoryUseCase(store, new FakeEmployeeGateway());

    private static Assignment startingOn(Employee employee, int month) {
        return new Assignment(employee, "office", LocalDate.of(2026, month, 1), Optional.empty());
    }

    @Test
    void returnsOnlyTheAssignmentsOfTheAssigneeInRegistrationOrder() {
        store.save("march", startingOn(ANA, 3));
        store.save("luis", startingOn(new Employee("E-002"), 2));
        store.save("january", startingOn(ANA, 1));
        assertEquals(List.of("march", "january"), List.copyOf(useCase.execute(ANA).keySet()));
    }

    @Test
    void findsTheAssigneeIgnoringCase() {
        store.save("ana", startingOn(ANA, 1));
        assertEquals(List.of("ana"), List.copyOf(useCase.execute(new Employee("e-001")).keySet()));
    }

    @Test
    void returnsTheHistoryOfADepartment() {
        Assignment restaurant = new Assignment(KITCHEN, "restaurant", LocalDate.of(2026, 1, 1), Optional.empty());
        store.save("kitchen", restaurant);
        store.save("ana", startingOn(ANA, 1));
        assertEquals(Map.of("kitchen", restaurant), useCase.execute(KITCHEN));
    }

    @Test
    void anAssigneeWithoutAssignmentsHasAnEmptyHistory() {
        assertTrue(useCase.execute(ANA).isEmpty());
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(new Employee("E-999")));
    }

    @Test
    void anUnknownDepartmentHasAnEmptyHistory() {
        assertTrue(useCase.execute(new Department("Laundry")).isEmpty());
    }
}
