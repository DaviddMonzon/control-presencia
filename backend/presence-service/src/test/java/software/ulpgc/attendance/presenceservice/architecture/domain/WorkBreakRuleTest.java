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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.MISSING_BREAK;

class WorkBreakRuleTest {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final WorkBreakRule STATUTORY = new WorkBreakRule(Duration.ofHours(6), Duration.ofMinutes(15));

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }

    @Test
    void needsPositiveTimes() {
        assertThrows(IllegalArgumentException.class, () -> new WorkBreakRule(null, Duration.ofMinutes(15)));
        assertThrows(IllegalArgumentException.class, () -> new WorkBreakRule(Duration.ofHours(6), Duration.ZERO));
    }

    @Test
    void continuousWorkOverTheLimitIsReportedAtItsExit() {
        assertEquals(List.of(new Incident(MISSING_BREAK, EIGHT.plusHours(7))), STATUTORY.of(List.of(), List.of(worked(EIGHT, EIGHT.plusHours(7)))));
    }

    @Test
    void continuousWorkOfExactlyTheLimitNeedsNoBreak() {
        assertEquals(List.of(), STATUTORY.of(List.of(), List.of(worked(EIGHT, EIGHT.plusHours(6)))));
    }

    @Test
    void breakOfTheMinimumSplitsTheWork() {
        List<WorkedPeriod> withBreak = List.of(worked(EIGHT, EIGHT.plusHours(4)), worked(EIGHT.plusMinutes(255), EIGHT.plusHours(8)));
        assertEquals(List.of(), STATUTORY.of(List.of(), withBreak));
    }

    @Test
    void breakShorterThanTheMinimumDoesNotCount() {
        List<WorkedPeriod> shortBreak = List.of(worked(EIGHT, EIGHT.plusHours(4)), worked(EIGHT.plusMinutes(250), EIGHT.plusHours(8)));
        assertEquals(List.of(new Incident(MISSING_BREAK, EIGHT.plusHours(8))), STATUTORY.of(List.of(), shortBreak));
    }

    @Test
    void shortBreaksJoinSeveralPeriodsIntoOneBlock() {
        List<WorkedPeriod> periods = List.of(worked(EIGHT, EIGHT.plusHours(2)), worked(EIGHT.plusMinutes(125), EIGHT.plusHours(4)),
                worked(EIGHT.plusMinutes(245), EIGHT.plusHours(7)), worked(EIGHT.plusHours(8), EIGHT.plusHours(9)));
        assertEquals(List.of(new Incident(MISSING_BREAK, EIGHT.plusHours(7))), STATUTORY.of(List.of(), periods));
    }

    @Test
    void splitScheduleHasItsBreakBetweenItsPeriods() {
        List<WorkedPeriod> split = List.of(worked(EIGHT, EIGHT.plusHours(5)), worked(EIGHT.plusHours(9), EIGHT.plusHours(13)));
        assertEquals(List.of(), STATUTORY.of(List.of(), split));
    }

    @Test
    void guardNeedsNoStatutoryBreak() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT, EIGHT.plusHours(24), true);
        assertEquals(List.of(), STATUTORY.of(List.of(guard), List.of(worked(EIGHT, EIGHT.plusHours(24)))));
    }

    @Test
    void periodWithoutExitIsNotCheckedYet() {
        assertEquals(List.of(), STATUTORY.of(List.of(), List.of(worked(EIGHT, null))));
    }
}
