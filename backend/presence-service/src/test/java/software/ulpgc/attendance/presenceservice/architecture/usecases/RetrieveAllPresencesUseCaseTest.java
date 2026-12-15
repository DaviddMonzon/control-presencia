package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceStatus;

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
}
