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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.MISSING_EXIT;

class MissingExitRuleTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final LocalDateTime NEXT_DAY = EIGHT.plusDays(1);

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }
    private static final List<WorkedPeriod> OPEN = List.of(worked(EIGHT, null));

    @Test
    void needsAValidToleranceAndTheCurrentTime() {
        assertThrows(IllegalArgumentException.class, () -> new MissingExitRule(null, EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new MissingExitRule(Duration.ofMinutes(-1), EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new MissingExitRule(TOLERANCE, null));
    }

    @Test
    void openPeriodIsAMissingExitOnceTheScheduledPeriodIsOver() {
        assertEquals(List.of(new Incident(MISSING_EXIT, EIGHT)),
                new MissingExitRule(TOLERANCE, MORNING.end().plusMinutes(6)).of(List.of(MORNING), OPEN));
        assertEquals(List.of(), new MissingExitRule(TOLERANCE, MORNING.end().plusMinutes(5)).of(List.of(MORNING), OPEN));
    }

    @Test
    void unscheduledOpenPeriodIsAMissingExitAfterADay() {
        assertEquals(1, new MissingExitRule(TOLERANCE, EIGHT.plusHours(25)).of(List.of(), OPEN).size());
        assertEquals(List.of(), new MissingExitRule(TOLERANCE, EIGHT.plusHours(23)).of(List.of(), OPEN));
    }

    @Test
    void closedPeriodHasNoMissingExit() {
        assertEquals(List.of(), new MissingExitRule(TOLERANCE, NEXT_DAY).of(List.of(MORNING), List.of(worked(EIGHT, MORNING.end()))));
    }
}
