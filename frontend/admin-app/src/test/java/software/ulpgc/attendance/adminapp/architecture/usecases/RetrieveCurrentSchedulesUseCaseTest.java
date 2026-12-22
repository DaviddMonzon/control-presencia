package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveCurrentSchedulesUseCaseTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveCurrentSchedulesUseCase useCase = new RetrieveCurrentSchedulesUseCase(backend.scheduleGateway(), backend.assignmentGateway());

    @Test
    void formerEmployeesHaveNoCurrentSchedule() {
        Assignment assignment = new Assignment(new Assignee.Department("Oficina"), "s1", TODAY, Optional.empty());
        backend.assignments.add(assignment);
        assertEquals(Map.of("0101", new CurrentSchedule("Oficina", assignment)), useCase.execute(List.of(FakeBackend.ANA, FakeBackend.IVAN), TODAY));
    }

    @Test
    void employeeWithoutAssignmentIsLeftOut() {
        assertEquals(Map.of(), useCase.execute(List.of(FakeBackend.ANA), TODAY));
    }
}
