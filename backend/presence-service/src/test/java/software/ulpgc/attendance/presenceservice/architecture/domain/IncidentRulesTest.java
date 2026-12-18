package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;

class IncidentRulesTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final IncidentRules AFTER_THE_DAY = rulesAt(EIGHT.plusDays(1));

    private static IncidentRules rulesAt(LocalDateTime now) {
        return new IncidentRules(TOLERANCE, now, WorkingTimeLimits.statutory(), List.of());
    }

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }

    private static List<IncidentType> typesOf(List<Incident> incidents) {
        return incidents.stream().map(Incident::type).toList();
    }

    @Test
    void needsAValidToleranceTheCurrentTimeTheLimitsAndThePreviousWorkday() {
        WorkingTimeLimits limits = WorkingTimeLimits.statutory();
        assertThrows(IllegalArgumentException.class, () -> new IncidentRules(null, EIGHT, limits, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new IncidentRules(Duration.ofMinutes(-1), EIGHT, limits, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new IncidentRules(TOLERANCE, null, limits, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new IncidentRules(TOLERANCE, EIGHT, null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new IncidentRules(TOLERANCE, EIGHT, limits, null));
    }

    @Test
    void workWithinTheToleranceHasNoIncidents() {
        assertEquals(List.of(), AFTER_THE_DAY.of(List.of(MORNING), List.of(worked(EIGHT.plusMinutes(5), MORNING.end().minusMinutes(5)))));
    }

    @Test
    void lateArrivalBeyondTheTolerance() {
        assertEquals(List.of(new Incident(LATE_ARRIVAL, EIGHT.plusMinutes(6))),
                AFTER_THE_DAY.of(List.of(MORNING), List.of(worked(EIGHT.plusMinutes(6), MORNING.end()))));
    }

    @Test
    void earlyDepartureBeyondTheTolerance() {
        assertEquals(List.of(new Incident(EARLY_DEPARTURE, MORNING.end().minusMinutes(6))),
                AFTER_THE_DAY.of(List.of(MORNING), List.of(worked(EIGHT, MORNING.end().minusMinutes(6)))));
    }

    @Test
    void earlyDepartureIsOnlyKnownOnceThePeriodIsOver() {
        IncidentRules duringTheBreak = rulesAt(EIGHT.plusHours(3));
        assertEquals(List.of(), duringTheBreak.of(List.of(MORNING), List.of(worked(EIGHT, EIGHT.plusHours(2)))));
    }

    @Test
    void scheduledPeriodWithoutWorkIsAnAbsenceOnceTheToleranceHasPassed() {
        assertEquals(List.of(new Incident(ABSENCE, EIGHT)), AFTER_THE_DAY.of(List.of(MORNING), List.of()));
        assertEquals(List.of(), rulesAt(EIGHT.plusMinutes(5)).of(List.of(MORNING), List.of()));
    }

    @Test
    void workOutsideTheScheduleIsUnscheduled() {
        assertEquals(List.of(new Incident(UNSCHEDULED_WORK, EIGHT.plusHours(9))),
                AFTER_THE_DAY.of(List.of(), List.of(worked(EIGHT.plusHours(9), EIGHT.plusHours(10)))));
    }

    @Test
    void openPeriodIsAMissingExitOnceThePeriodIsOver() {
        List<WorkedPeriod> open = List.of(worked(EIGHT, null));
        assertEquals(List.of(new Incident(MISSING_EXIT, EIGHT)), AFTER_THE_DAY.of(List.of(MORNING), open));
        assertEquals(List.of(), rulesAt(EIGHT.plusHours(2)).of(List.of(MORNING), open));
    }

    @Test
    void unscheduledOpenPeriodIsAMissingExitAfterADay() {
        List<WorkedPeriod> open = List.of(worked(EIGHT, null));
        assertEquals(List.of(UNSCHEDULED_WORK, MISSING_EXIT), typesOf(rulesAt(EIGHT.plusHours(25)).of(List.of(), open)));
        assertEquals(List.of(UNSCHEDULED_WORK), typesOf(rulesAt(EIGHT.plusHours(23)).of(List.of(), open)));
    }

    @Test
    void longDayWithoutBreakAfterAShortRestBreaksTheLegalLimits() {
        List<WorkedPeriod> yesterday = List.of(worked(EIGHT.minusHours(12), EIGHT.minusHours(2)));
        IncidentRules rules = new IncidentRules(TOLERANCE, EIGHT.plusDays(1), WorkingTimeLimits.statutory().withClockedBreaks(), yesterday);
        assertEquals(List.of(SHORT_REST, OVERTIME, MISSING_BREAK),
                typesOf(rules.of(List.of(MORNING), List.of(worked(EIGHT, EIGHT.plusHours(10))))));
    }

    @Test
    void breaksAreNotCheckedWhenTheyAreNotClocked() {
        assertEquals(List.of(OVERTIME), typesOf(AFTER_THE_DAY.of(List.of(MORNING), List.of(worked(EIGHT, EIGHT.plusHours(10))))));
    }
}
