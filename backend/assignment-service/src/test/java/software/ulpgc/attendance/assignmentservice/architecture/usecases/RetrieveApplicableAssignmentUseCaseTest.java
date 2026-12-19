package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.time.LocalDate;
import java.util.Map;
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

    private String scheduleOf(String code, LocalDate date) {
        return useCase.execute(code, date).getValue().scheduleId();
    }

    @Test
    void returnsTheAssignmentWithItsId() {
        Assignment office = assignment(ANA, "office", JANUARY_1, null);
        store.save("ana", office);
        assertEquals(Map.entry("ana", office), useCase.execute("E-001", MARCH_1));
    }

    @Test
    void personalAssignmentPrevailsOverTheDepartmentOne() {
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        store.save("kitchen", assignment(KITCHEN, "restaurant", JANUARY_1, null));
        assertEquals("office", scheduleOf("E-001", MARCH_1));
    }

    @Test
    void departmentAssignmentAppliesOutsideThePersonalPeriod() {
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        store.save("kitchen", assignment(KITCHEN, "restaurant", JANUARY_1, null));
        assertEquals("restaurant", scheduleOf("E-001", MARCH_31.plusDays(1)));
        assertEquals("restaurant", scheduleOf("E-002", MARCH_1));
    }

    @Test
    void assignmentThatStartsLaterPrevailsWhateverTheOrderOfRegistration() {
        store.save("temporary", assignment(ANA, "ward", MARCH_1, MARCH_31));
        store.save("permanent", assignment(ANA, "office", JANUARY_1, null));
        assertEquals("office", scheduleOf("E-001", MARCH_1.minusDays(1)));
        assertEquals("ward", scheduleOf("E-001", MARCH_1));
        assertEquals("office", scheduleOf("E-001", MARCH_31.plusDays(1)));
    }

    @Test
    void assignmentRegisteredLateForAnOldPeriodDoesNotHideTheCurrentOne() {
        store.save("current", assignment(ANA, "office", JANUARY_1, null));
        store.save("old", assignment(ANA, "ward", JANUARY_1.minusYears(1), null));
        assertEquals("office", scheduleOf("E-001", MARCH_1));
        assertEquals("ward", scheduleOf("E-001", JANUARY_1.minusDays(1)));
    }

    @Test
    void latestRegisteredAssignmentPrevailsWhenBothStartTheSameDay() {
        store.save("wrong", assignment(ANA, "office", JANUARY_1, null));
        store.save("fixed", assignment(ANA, "restaurant", JANUARY_1, null));
        assertEquals("restaurant", scheduleOf("E-001", JANUARY_1));
    }

    @Test
    void previousAssignmentResumesAfterATemporaryOne() {
        store.save("office", assignment(ANA, "office", JANUARY_1, null));
        store.save("ward", assignment(ANA, "ward", MARCH_1, MARCH_31));
        assertEquals("office", scheduleOf("E-001", MARCH_1.minusDays(1)));
        assertEquals("ward", scheduleOf("E-001", MARCH_1));
        assertEquals("ward", scheduleOf("E-001", MARCH_31));
        assertEquals("office", scheduleOf("E-001", MARCH_31.plusDays(1)));
    }

    @Test
    void findsTheEmployeeAndDepartmentIgnoringCase() {
        store.save("ana", assignment(ANA, "office", MARCH_1, MARCH_31));
        store.save("kitchen", assignment(new Department("KITCHEN"), "restaurant", JANUARY_1, null));
        assertEquals("office", scheduleOf("e-001", MARCH_1));
        assertEquals("restaurant", scheduleOf("e-001", JANUARY_1));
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
