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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.UNSCHEDULED_WORK;

class UnscheduledWorkRuleTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final LocalDateTime NEXT_DAY = EIGHT.plusDays(1);

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }
    private static final UnscheduledWorkRule RULE = new UnscheduledWorkRule();

    @Test
    void workOutsideTheScheduleIsUnscheduled() {
        assertEquals(List.of(new Incident(UNSCHEDULED_WORK, EIGHT.plusHours(9))),
                RULE.of(List.of(MORNING), List.of(worked(EIGHT.plusHours(9), EIGHT.plusHours(10)))));
    }

    @Test
    void workOnADayOffIsUnscheduled() {
        assertEquals(1, RULE.of(List.of(), List.of(worked(EIGHT, null))).size());
    }

    @Test
    void workThatTouchesTheScheduleIsScheduled() {
        assertEquals(List.of(), RULE.of(List.of(MORNING), List.of(worked(EIGHT.minusHours(1), EIGHT.plusMinutes(1)))));
    }
}
