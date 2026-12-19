package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.EARLY_DEPARTURE;

class EarlyDepartureRuleTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final LocalDateTime NEXT_DAY = EIGHT.plusDays(1);

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }
    private static final EarlyDepartureRule RULE = new EarlyDepartureRule(TOLERANCE, NEXT_DAY);

    @Test
    void needsAValidToleranceAndTheCurrentTime() {
        assertThrows(IllegalArgumentException.class, () -> new EarlyDepartureRule(null, EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new EarlyDepartureRule(Duration.ofMinutes(-1), EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new EarlyDepartureRule(TOLERANCE, null));
    }

    @Test
    void departureWithinTheToleranceIsOnTime() {
        assertEquals(List.of(), RULE.of(List.of(MORNING), List.of(worked(EIGHT, MORNING.end().minusMinutes(5)))));
    }

    @Test
    void departureBeyondTheToleranceIsEarly() {
        assertEquals(List.of(new Incident(EARLY_DEPARTURE, MORNING.end().minusMinutes(6))),
                RULE.of(List.of(MORNING), List.of(worked(EIGHT, MORNING.end().minusMinutes(6)))));
    }

    @Test
    void onlyTheLastDepartureOfThePeriodCounts() {
        List<WorkedPeriod> back = List.of(worked(EIGHT.plusHours(3), MORNING.end()), worked(EIGHT, EIGHT.plusHours(2)));
        assertEquals(List.of(), RULE.of(List.of(MORNING), back));
    }

    @Test
    void earlyDepartureIsOnlyKnownOnceThePeriodIsOver() {
        EarlyDepartureRule duringTheBreak = new EarlyDepartureRule(TOLERANCE, EIGHT.plusHours(3));
        assertEquals(List.of(), duringTheBreak.of(List.of(MORNING), List.of(worked(EIGHT, EIGHT.plusHours(2)))));
    }

    @Test
    void openPeriodHasNoDeparture() {
        assertEquals(List.of(), RULE.of(List.of(MORNING), List.of(worked(EIGHT, null))));
    }

    @Test
    void leavingAGuardBeforeItEndsIsAnEarlyDeparture() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT, EIGHT.plusDays(1), true);
        EarlyDepartureRule afterTheGuard = new EarlyDepartureRule(TOLERANCE, EIGHT.plusDays(2));
        assertEquals(List.of(new Incident(EARLY_DEPARTURE, EIGHT.plusHours(12))),
                afterTheGuard.of(List.of(guard), List.of(worked(EIGHT, EIGHT.plusHours(12)))));
    }
}
