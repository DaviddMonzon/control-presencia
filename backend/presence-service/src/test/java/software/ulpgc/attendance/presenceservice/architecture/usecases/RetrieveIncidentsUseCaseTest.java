package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;
import static software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCaseTest.*;

class RetrieveIncidentsUseCaseTest {
    private static final EnumSet<IncidentType> ALL = EnumSet.allOf(IncidentType.class);
    private final RetrieveIncidentsUseCase useCase =
            new RetrieveIncidentsUseCase(new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-002", HIRED, "E-003", FORMER)),
                    new RetrievePresenceReportUseCase(RetrievePresenceUseCaseTest.useCase(NEXT_WEEK), NEXT_WEEK));

    @Test
    void groupsTheIncidentsOfThePeriodByEmployee() {
        Map<String, List<Incident>> incidents = useCase.execute(MONDAY, MONDAY.plusDays(1), ALL);
        assertEquals(List.of("E-001"), List.copyOf(incidents.keySet()));
        assertEquals(List.of(IncidentType.LATE_ARRIVAL, IncidentType.ABSENCE),
                incidents.get("E-001").stream().map(Incident::type).toList());
    }

    @Test
    void keepsOnlyTheRequestedTypes() {
        Map<String, List<Incident>> incidents = useCase.execute(MONDAY, MONDAY.plusDays(1), EnumSet.of(ABSENCE));
        assertEquals(List.of(ABSENCE), incidents.get("E-001").stream().map(Incident::type).toList());
    }

    @Test
    void employeesWithoutIncidentsOfTheRequestedTypesAreLeftOut() {
        assertTrue(useCase.execute(MONDAY, MONDAY.plusDays(1), EnumSet.of(UNSCHEDULED_WORK)).isEmpty());
    }

    @Test
    void employeesWithoutIncidentsAreLeftOut() {
        assertTrue(useCase.execute(MONDAY.minusDays(3), MONDAY.minusDays(3), ALL).isEmpty());
    }

    @Test
    void leavesOutEmployeesWhoseScheduleDoesNotExist() {
        RetrieveIncidentsUseCase withInconsistency = new RetrieveIncidentsUseCase(
                new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-005", HIRED)), new RetrievePresenceReportUseCase(RetrievePresenceUseCaseTest.useCase(NEXT_WEEK), NEXT_WEEK));
        assertEquals(List.of("E-001"), List.copyOf(withInconsistency.execute(MONDAY, MONDAY.plusDays(1), ALL).keySet()));
    }

    @Test
    void employeesAreCalculatedAtTheSameTime() {
        EmployeeGateway employees = BarrierEmployeeGateway.of(new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-004", HIRED)));
        RetrievePresenceReportUseCase report = new RetrievePresenceReportUseCase(RetrievePresenceUseCaseTest.useCase(NEXT_WEEK, WorkingTimeLimits.statutory(), employees), NEXT_WEEK);
        assertEquals(List.of("E-001", "E-004"), List.copyOf(new RetrieveIncidentsUseCase(employees, report).execute(MONDAY, MONDAY, ALL).keySet()));
    }
}
