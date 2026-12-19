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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.LATE_ARRIVAL;

class LateArrivalRuleTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final LocalDateTime NEXT_DAY = EIGHT.plusDays(1);

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }
    private static final LateArrivalRule RULE = new LateArrivalRule(TOLERANCE, NEXT_DAY);

    @Test
    void needsAValidToleranceAndTheCurrentTime() {
        assertThrows(IllegalArgumentException.class, () -> new LateArrivalRule(null, EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new LateArrivalRule(Duration.ofMinutes(-1), EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new LateArrivalRule(TOLERANCE, null));
    }

    @Test
    void arrivalWithinTheToleranceIsOnTime() {
        assertEquals(List.of(), RULE.of(List.of(MORNING), List.of(worked(EIGHT.plusMinutes(5), MORNING.end()))));
    }

    @Test
    void arrivalBeyondTheToleranceIsLate() {
        assertEquals(List.of(new Incident(LATE_ARRIVAL, EIGHT.plusMinutes(6))),
                RULE.of(List.of(MORNING), List.of(worked(EIGHT.plusMinutes(6), MORNING.end()))));
    }

    @Test
    void onlyTheFirstArrivalOfThePeriodCounts() {
        List<WorkedPeriod> back = List.of(worked(EIGHT.plusHours(3), MORNING.end()), worked(EIGHT, EIGHT.plusHours(2)));
        assertEquals(List.of(), RULE.of(List.of(MORNING), back));
    }

    @Test
    void periodWithoutWorkIsNotLate() {
        assertEquals(List.of(), RULE.of(List.of(MORNING), List.of()));
    }

    @Test
    void lateArrivalToAGuardIsLate() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT, NEXT_DAY, true);
        assertEquals(List.of(new Incident(LATE_ARRIVAL, EIGHT.plusMinutes(30))),
                RULE.of(List.of(guard), List.of(worked(EIGHT.plusMinutes(30), NEXT_DAY))));
    }
}
