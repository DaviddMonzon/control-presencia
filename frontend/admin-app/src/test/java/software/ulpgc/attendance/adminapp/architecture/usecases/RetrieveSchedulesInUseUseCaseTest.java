package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.ActiveAssignments;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveSchedulesInUseUseCaseTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveSchedulesInUseUseCase useCase = new RetrieveSchedulesInUseUseCase(backend.scheduleGateway(), backend.assignmentGateway());

    @Test
    void joinsEachScheduleWithItsActiveAssignments() {
        Assignment active = new Assignment(new Assignee.Department("Oficina"), "s1", TODAY.minusDays(9), Optional.empty());
        backend.assignments.add(active);
        backend.assignments.add(new Assignment(new Assignee.Person("0101"), "s1", TODAY.minusDays(9), Optional.of(TODAY.minusDays(1))));
        Assignment other = new Assignment(new Assignee.Person("0101"), "s2", TODAY, Optional.empty());
        backend.assignments.add(other);
        assertEquals(List.of(new ScheduleUse(FakeBackend.OFFICE, List.of(), new ActiveAssignments(List.of(active, other)))), useCase.execute(TODAY, TODAY.plusDays(6), TODAY));
        assertEquals(List.of(active), useCase.execute("s1", TODAY, TODAY.plusDays(6), TODAY).assignments());
    }

    @Test
    void unknownScheduleIsReported() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute("s9", TODAY, TODAY, TODAY));
    }
}
