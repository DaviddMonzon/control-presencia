package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AssignScheduleUseCaseTest {
    @Test
    void createsTheAssignment() {
        FakeBackend backend = new FakeBackend();
        Assignment assignment = new Assignment(new Assignee.Person("0101"), "s1", LocalDate.of(2026, 12, 1), Optional.empty());
        new AssignScheduleUseCase(backend.assignmentGateway()).execute(assignment);
        assertEquals(List.of(assignment), backend.assignments);
    }
}
