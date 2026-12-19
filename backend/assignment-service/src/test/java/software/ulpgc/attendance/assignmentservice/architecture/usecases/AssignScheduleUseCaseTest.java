package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AssignScheduleUseCaseTest {
    private static final Employee ANA = new Employee("E-001");
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final AssignScheduleUseCase useCase = new AssignScheduleUseCase(store,
            new FakeEmployeeGateway(), new FakeScheduleGateway());

    private static Assignment assignment(Assignee assignee, String scheduleId, LocalDate start) {
        return new Assignment(assignee, scheduleId, start, Optional.empty());
    }

    @Test
    void storesTheAssignmentUnderANewId() {
        Assignment office = assignment(ANA, "office", JANUARY_1);
        String id = useCase.execute(office);
        assertEquals(Optional.of(office), store.load(id));
    }

    @Test
    void givesEachAssignmentADifferentId() {
        assertNotEquals(useCase.execute(assignment(ANA, "office", JANUARY_1)), useCase.execute(assignment(ANA, "office", JANUARY_1)));
    }

    @Test
    void unknownDepartmentIsNotFoundAndNothingIsStored() {
        assertThrows(DepartmentNotFoundException.class, () -> useCase.execute(assignment(new Department("Kitchn"), "office", JANUARY_1)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void storesTheDepartmentAsTheEmployeesHaveIt() {
        String id = useCase.execute(assignment(new Department("kitchen"), "restaurant", JANUARY_1));
        assertEquals(Optional.of(assignment(new Department("Kitchen"), "restaurant", JANUARY_1)), store.load(id));
    }

    @Test
    void employeeWhoIsNotWorkingWhenTheAssignmentStartsCannotBeAssigned() {
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(assignment(new Employee("E-003"), "ward", JANUARY_1)));
        assertThrows(InactiveEmployeeException.class, () -> useCase.execute(assignment(ANA, "office", LocalDate.of(2024, 12, 31))));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void neverChangesPreviousAssignments() {
        Assignment office = assignment(ANA, "office", JANUARY_1);
        Assignment ward = new Assignment(ANA, "ward", LocalDate.of(2026, 3, 1), Optional.of(LocalDate.of(2026, 3, 31)));
        String first = useCase.execute(office);
        String second = useCase.execute(ward);
        assertEquals(List.of(first, second), List.copyOf(store.all().keySet()));
        assertEquals(Optional.of(office), store.load(first));
    }

    @Test
    void unknownEmployeeIsNotFoundAndNothingIsStored() {
        Assignment unknown = assignment(new Employee("E-999"), "office", JANUARY_1);
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute(unknown));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void unknownScheduleIsNotFoundAndNothingIsStored() {
        assertThrows(ScheduleNotFoundException.class, () -> useCase.execute(assignment(ANA, "unknown", JANUARY_1)));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void storesTheCodeAsTheEmployeeServiceWritesIt() {
        String id = useCase.execute(assignment(new Employee("e-001"), "office", JANUARY_1));
        assertEquals(Optional.of(assignment(ANA, "office", JANUARY_1)), store.load(id));
    }
}
