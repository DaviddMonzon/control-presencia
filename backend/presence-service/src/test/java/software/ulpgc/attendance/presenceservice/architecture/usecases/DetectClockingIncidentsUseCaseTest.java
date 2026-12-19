package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCaseTest.MONDAY;

class DetectClockingIncidentsUseCaseTest {
    private static final LocalDateTime NIGHT_ENTRY = MONDAY.atTime(22, 10);
    private final InMemoryAlertStore alerts = new InMemoryAlertStore();

    private DetectClockingIncidentsUseCase useCaseAt(LocalDateTime now) {
        return useCaseAt(now, WorkingTimeLimits.statutory());
    }

    private DetectClockingIncidentsUseCase useCaseAt(LocalDateTime now, WorkingTimeLimits limits) {
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new DetectClockingIncidentsUseCase(new RetrievePresenceReportUseCase(RetrievePresenceUseCaseTest.useCase(clock, limits), clock),
                alerts, Duration.ofMinutes(15), clock);
    }

    @Test
    void recentLateEntryLeavesAnAlert() {
        useCaseAt(NIGHT_ENTRY.plusMinutes(2)).execute("c-1", "E-001", Clocking.in(NIGHT_ENTRY));
        assertEquals(List.of(new Alert("E-001", new Incident(IncidentType.LATE_ARRIVAL, NIGHT_ENTRY))), List.copyOf(alerts.all().values()));
    }

    @Test
    void entryOnTimeLeavesNoAlert() {
        useCaseAt(MONDAY.atTime(8, 2)).execute("c-1", "E-004", Clocking.in(MONDAY.atTime(8, 0)));
        assertTrue(alerts.all().isEmpty());
    }

    @Test
    void entryOlderThanTheWindowIsIgnored() {
        useCaseAt(NIGHT_ENTRY.plusMinutes(16)).execute("c-1", "E-001", Clocking.in(NIGHT_ENTRY));
        assertTrue(alerts.all().isEmpty());
    }

    @Test
    void exitWithinTheLimitsLeavesNoAlert() {
        useCaseAt(MONDAY.plusDays(1).atTime(6, 1)).execute("c-1", "E-001", Clocking.out(MONDAY.plusDays(1).atTime(6, 0)));
        assertTrue(alerts.all().isEmpty());
    }

    @Test
    void employeeWithoutScheduleLeavesNoAlert() {
        useCaseAt(MONDAY.atTime(9, 0)).execute("c-1", "E-002", Clocking.in(MONDAY.atTime(9, 0)));
        assertTrue(alerts.all().isEmpty());
    }

    @Test
    void unknownEmployeeIsReported() {
        assertThrows(EmployeeNotFoundException.class, () -> useCaseAt(NIGHT_ENTRY).execute("c-1", "E-999", Clocking.in(NIGHT_ENTRY)));
    }

    @Test
    void recentEntryAfterAShortRestLeavesAnAlert() {
        LocalDateTime entry = MONDAY.plusDays(1).atTime(6, 0);
        useCaseAt(entry.plusMinutes(2)).execute("c-1", "E-006", Clocking.in(entry));
        assertEquals(List.of(new Alert("E-006", new Incident(IncidentType.SHORT_REST, entry))), List.copyOf(alerts.all().values()));
    }

    @Test
    void recentExitAfterALongDayLeavesAnOvertimeAlert() {
        LocalDateTime exit = MONDAY.atTime(19, 0);
        useCaseAt(exit.plusMinutes(1)).execute("c-1", "E-006", Clocking.out(exit));
        assertEquals(List.of(new Alert("E-006", new Incident(IncidentType.OVERTIME, exit))), List.copyOf(alerts.all().values()));
    }

    @Test
    void recentExitWithoutAClockedBreakLeavesAnAlertWhenBreaksAreClocked() {
        LocalDateTime exit = MONDAY.atTime(19, 0);
        useCaseAt(exit.plusMinutes(1), WorkingTimeLimits.statutory().withClockedBreaks()).execute("c-1", "E-006", Clocking.out(exit));
        assertTrue(alerts.all().values().contains(new Alert("E-006", new Incident(IncidentType.MISSING_BREAK, exit))));
        assertEquals(2, alerts.all().size());
    }

    @Test
    void alertIsNamedAfterTheClockingAndTheIncident() {
        useCaseAt(NIGHT_ENTRY.plusMinutes(2)).execute("c-1", "E-001", Clocking.in(NIGHT_ENTRY));
        assertEquals(List.of("c-1-LATE_ARRIVAL"), List.copyOf(alerts.all().keySet()));
    }

    @Test
    void clockingDeliveredTwiceLeavesASingleAlert() {
        DetectClockingIncidentsUseCase useCase = useCaseAt(NIGHT_ENTRY.plusMinutes(2));
        useCase.execute("c-1", "E-001", Clocking.in(NIGHT_ENTRY));
        useCase.execute("c-1", "E-001", Clocking.in(NIGHT_ENTRY));
        assertEquals(1, alerts.all().size());
    }
}
