package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.SHORT_REST;

class RestBetweenWorkdaysRuleTest {
    private static final Duration TWELVE_HOURS = Duration.ofHours(12);
    private static final LocalDateTime MONDAY_EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final List<WorkedPeriod> MONDAY = List.of(worked(MONDAY_EIGHT, MONDAY_EIGHT.plusHours(4)),
            worked(MONDAY_EIGHT.plusHours(5), MONDAY_EIGHT.plusHours(12)));

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }

    private static List<WorkedPeriod> tuesdayFrom(int hour) {
        return List.of(worked(MONDAY_EIGHT.plusDays(1).withHour(hour), MONDAY_EIGHT.plusDays(1).withHour(hour + 4)));
    }

    @Test
    void needsAPositiveMinimumAndThePreviousWorkday() {
        assertThrows(IllegalArgumentException.class, () -> new RestBetweenWorkdaysRule(null, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> new RestBetweenWorkdaysRule(Duration.ZERO, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> new RestBetweenWorkdaysRule(TWELVE_HOURS, null));
    }

    @Test
    void restShorterThanTheMinimumIsReportedAtTheFirstEntry() {
        assertEquals(List.of(new Incident(SHORT_REST, MONDAY_EIGHT.plusDays(1).withHour(7))),
                new RestBetweenWorkdaysRule(TWELVE_HOURS, MONDAY).of(List.of(), tuesdayFrom(7)));
    }

    @Test
    void restOfExactlyTheMinimumIsEnough() {
        assertEquals(List.of(), new RestBetweenWorkdaysRule(TWELVE_HOURS, MONDAY).of(List.of(), tuesdayFrom(8)));
    }

    @Test
    void restIsCountedFromTheLastExitOfThePreviousWorkday() {
        assertEquals(List.of(), new RestBetweenWorkdaysRule(Duration.ofHours(11), MONDAY).of(List.of(), tuesdayFrom(7)));
    }

    @Test
    void dayWithoutWorkHasNoRestToCheck() {
        assertEquals(List.of(), new RestBetweenWorkdaysRule(TWELVE_HOURS, MONDAY).of(List.of(), List.of()));
    }

    @Test
    void previousDayWithoutAnExitHasNoRestToCheck() {
        List<WorkedPeriod> forgotten = List.of(worked(MONDAY_EIGHT, null));
        assertEquals(List.of(), new RestBetweenWorkdaysRule(TWELVE_HOURS, forgotten).of(List.of(), tuesdayFrom(7)));
        assertEquals(List.of(), new RestBetweenWorkdaysRule(TWELVE_HOURS, List.of()).of(List.of(), tuesdayFrom(7)));
    }
}
