package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveAssignmentUseCaseTest {
    private final Assignment office = new Assignment(new Employee("E-001"), "office", LocalDate.of(2026, 1, 1), Optional.empty());
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final RetrieveAssignmentUseCase useCase = new RetrieveAssignmentUseCase(store);

    @Test
    void returnsTheStoredAssignment() {
        store.save("1", office);
        assertEquals(office, useCase.execute("1"));
    }

    @Test
    void unknownAssignmentIsNotFound() {
        assertThrows(AssignmentNotFoundException.class, () -> useCase.execute("unknown"));
    }
}
