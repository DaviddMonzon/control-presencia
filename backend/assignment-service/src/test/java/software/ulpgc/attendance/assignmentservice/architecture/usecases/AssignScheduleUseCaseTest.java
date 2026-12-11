package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.*;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AssignScheduleUseCaseTest {
    private static final Employee ANA = new Employee("E-001");
    private static final Department KITCHEN = new Department("Kitchen");
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate MARCH_1 = LocalDate.of(2026, 3, 1);
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final AssignScheduleUseCase useCase = new AssignScheduleUseCase(store,
            new FakeEmployeeGateway(), new FakeScheduleGateway());

    private static Assignment assignment(Assignee assignee, String scheduleId, LocalDate start, LocalDate end) {
        return new Assignment(assignee, scheduleId, start, Optional.ofNullable(end));
    }

    @Test
    void storesTheAssignmentUnderANewId() {
        Assignment office = assignment(ANA, "office", JANUARY_1, null);
        String id = useCase.execute(office);
        assertEquals(Optional.of(office), store.load(id));
    }

    @Test
    void givesEachAssignmentADifferentId() {
        assertNotEquals(useCase.execute(assignment(ANA, "office", JANUARY_1, null)),
                useCase.execute(assignment(KITCHEN, "office", JANUARY_1, null)));
    }

    @Test
    void acceptsAnyDepartment() {
        assertDoesNotThrow(() -> useCase.execute(assignment(new Department("Laundry"), "office", JANUARY_1, null)));
    }

    @Test
    void unknownEmployeeIsNotFoundAndNothingIsStored() {
        Assignment unknown = assignment(new Employee("E-999"), "office", JANUARY_1, null);
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(unknown));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void unknownScheduleIsNotFoundAndNothingIsStored() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute(assignment(ANA, "unknown", JANUARY_1, null)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void closesTheCurrentAssignmentTheDayBeforeAndKeepsIt() {
        String first = useCase.execute(assignment(ANA, "office", JANUARY_1, null));
        String second = useCase.execute(assignment(ANA, "restaurant", MARCH_1, null));
        assertEquals(Optional.of(assignment(ANA, "office", JANUARY_1, MARCH_1.minusDays(1))), store.load(first));
        assertEquals(Optional.of(assignment(ANA, "restaurant", MARCH_1, null)), store.load(second));
    }

    @Test
    void onlyTheLatestAssignmentIsClosed() {
        String first = useCase.execute(assignment(ANA, "office", JANUARY_1, null));
        useCase.execute(assignment(ANA, "restaurant", MARCH_1, null));
        useCase.execute(assignment(ANA, "ward", LocalDate.of(2026, 6, 1), null));
        assertEquals(Optional.of(assignment(ANA, "office", JANUARY_1, MARCH_1.minusDays(1))), store.load(first));
        assertEquals(3, store.all().size());
    }

    @Test
    void doesNotCloseAssignmentsOfOtherAssignees() {
        String kitchen = useCase.execute(assignment(KITCHEN, "restaurant", JANUARY_1, null));
        useCase.execute(assignment(ANA, "office", MARCH_1, null));
        assertEquals(Optional.of(assignment(KITCHEN, "restaurant", JANUARY_1, null)), store.load(kitchen));
    }

    @Test
    void rejectsAnAssignmentStartingOnOrBeforeTheCurrentOne() {
        String current = useCase.execute(assignment(ANA, "office", MARCH_1, null));
        assertThrows(OverlappingAssignmentException.class, () -> useCase.execute(assignment(ANA, "restaurant", MARCH_1, null)));
        assertThrows(OverlappingAssignmentException.class, () -> useCase.execute(assignment(ANA, "restaurant", JANUARY_1, null)));
        assertEquals(List.of(current), List.copyOf(store.all().keySet()));
        assertEquals(Optional.of(assignment(ANA, "office", MARCH_1, null)), store.load(current));
    }
}
