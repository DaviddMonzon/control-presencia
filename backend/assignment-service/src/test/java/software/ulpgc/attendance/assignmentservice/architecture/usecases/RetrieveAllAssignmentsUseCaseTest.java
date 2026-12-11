package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetrieveAllAssignmentsUseCaseTest {
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final RetrieveAllAssignmentsUseCase useCase = new RetrieveAllAssignmentsUseCase(store);

    @Test
    void returnsNothingWhenThereAreNoAssignments() {
        assertTrue(useCase.execute().isEmpty());
    }

    @Test
    void returnsEveryAssignmentInStoreOrder() {
        store.save("b", new Assignment(new Employee("E-001"), "office", JANUARY_1, Optional.empty()));
        store.save("a", new Assignment(new Department("Kitchen"), "restaurant", JANUARY_1, Optional.empty()));
        assertEquals(List.of("b", "a"), List.copyOf(useCase.execute().keySet()));
    }
}
