package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceStatus;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCaseTest.*;

class RetrieveAllPresencesUseCaseTest {
    private final RetrieveAllPresencesUseCase useCase =
            new RetrieveAllPresencesUseCase(new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-002", HIRED, "E-003", FORMER)),
                    RetrievePresenceUseCaseTest.useCase(NEXT_WEEK));

    @Test
    void leavesOutEmployeesWithoutScheduleOrNotWorkingThere() {
        assertEquals(Set.of("E-001"), useCase.execute(MONDAY).keySet());
    }

    @Test
    void includesEmployeesWhoClockedWithoutSchedule() {
        assertEquals(Set.of("E-001", "E-008"), new RetrieveAllPresencesUseCase(new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-008", HIRED)),
                RetrievePresenceUseCaseTest.useCase(NEXT_WEEK)).execute(MONDAY).keySet());
    }

    @Test
    void givesThePresenceOfEachEmployee() {
        assertEquals(PresenceStatus.LATE, useCase.execute(MONDAY).get("E-001").status());
    }

    @Test
    void futureDatesAreRejected() {
        assertThrows(FutureDateException.class, () -> useCase.execute(MONDAY.plusDays(8)));
    }

    @Test
    void leavesOutEmployeesWhoseScheduleDoesNotExist() {
        RetrieveAllPresencesUseCase withInconsistency = new RetrieveAllPresencesUseCase(
                new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-005", HIRED)), RetrievePresenceUseCaseTest.useCase(NEXT_WEEK));
        assertEquals(Set.of("E-001"), withInconsistency.execute(MONDAY).keySet());
    }

    @Test
    void employeesAreCalculatedAtTheSameTime() {
        EmployeeGateway employees = BarrierEmployeeGateway.of(new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-004", HIRED, "E-006", HIRED)));
        assertEquals(Set.of("E-001", "E-004", "E-006"), new RetrieveAllPresencesUseCase(employees,
                RetrievePresenceUseCaseTest.useCase(NEXT_WEEK, WorkingTimeLimits.statutory(), employees)).execute(MONDAY).keySet());
    }
}
