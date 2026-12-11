package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveApplicableAssignmentUseCaseTest {
    private static final Employee ANA = new Employee("E-001");
    private static final Department KITCHEN = new Department("Kitchen");
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate MARCH_1 = LocalDate.of(2026, 3, 1);
    private static final LocalDate MARCH_31 = LocalDate.of(2026, 3, 31);
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore();
    private final RetrieveApplicableAssignmentUseCase useCase =
            new RetrieveApplicableAssignmentUseCase(store, new FakeEmployeeGateway());

    private static Assignment assignment(Assignee assignee, String scheduleId, LocalDate start, LocalDate end) {
        return new Assignment(assignee, scheduleId, start, Optional.ofNullable(end));
    }

    @Test
    void personalAssignmentPrevailsOverTheDepartmentOne() {
        store.save("kitchen", assignment(KITCHEN, "restaurant", JANUARY_1, null));
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        assertEquals("office", useCase.execute("E-001", MARCH_1).scheduleId());
    }

    @Test
    void departmentAssignmentAppliesOutsideThePersonalPeriod() {
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        store.save("kitchen", assignment(KITCHEN, "restaurant", JANUARY_1, null));
        assertEquals("restaurant", useCase.execute("E-001", MARCH_31.plusDays(1)).scheduleId());
        assertEquals("restaurant", useCase.execute("E-002", MARCH_1).scheduleId());
    }

    @Test
    void returnsTheAssignmentThatCoversTheDate() {
        store.save("january", assignment(ANA, "office", JANUARY_1, MARCH_1.minusDays(1)));
        store.save("march", assignment(ANA, "ward", MARCH_1, null));
        assertEquals(assignment(ANA, "office", JANUARY_1, MARCH_1.minusDays(1)), useCase.execute("E-001", JANUARY_1));
        assertEquals("ward", useCase.execute("E-001", MARCH_31).scheduleId());
    }

    @Test
    void unknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999", MARCH_1));
    }

    @Test
    void employeeWithoutAssignmentsHasNoScheduleAssigned() {
        store.save("nursing", assignment(new Department("Nursing"), "ward", JANUARY_1, null));
        store.save("luis", assignment(new Employee("E-002"), "office", JANUARY_1, null));
        assertThrows(ScheduleNotAssignedException.class, () -> useCase.execute("E-001", MARCH_1));
    }

    @Test
    void dateOutsideEveryAssignmentIsReported() {
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        store.save("kitchen", assignment(KITCHEN, "restaurant", MARCH_1, null));
        assertThrows(DateOutsideAssignmentException.class, () -> useCase.execute("E-001", JANUARY_1));
    }
}
