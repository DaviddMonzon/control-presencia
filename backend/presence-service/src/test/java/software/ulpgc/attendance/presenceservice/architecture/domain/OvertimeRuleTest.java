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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.OVERTIME;

class OvertimeRuleTest {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final OvertimeRule NINE_HOURS = new OvertimeRule(Duration.ofHours(9));

    private static List<WorkedPeriod> workedUntil(int hours) {
        return List.of(new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusHours(4))),
                new WorkedPeriod(EIGHT.plusHours(5), Optional.of(EIGHT.plusHours(hours))));
    }

    @Test
    void needsAPositiveMaximum() {
        assertThrows(IllegalArgumentException.class, () -> new OvertimeRule(null));
        assertThrows(IllegalArgumentException.class, () -> new OvertimeRule(Duration.ZERO));
    }

    @Test
    void workOverTheMaximumIsOvertimeReportedAtTheLastExit() {
        assertEquals(List.of(new Incident(OVERTIME, EIGHT.plusHours(12))), NINE_HOURS.of(List.of(), workedUntil(12)));
        assertEquals(Duration.ofHours(2), NINE_HOURS.excessOf(List.of(), workedUntil(12)));
    }

    @Test
    void workOfExactlyTheMaximumIsNotOvertime() {
        assertEquals(List.of(), NINE_HOURS.of(List.of(), workedUntil(10)));
        assertEquals(Duration.ZERO, NINE_HOURS.excessOf(List.of(), workedUntil(10)));
    }

    @Test
    void workDuringAGuardIsNotOvertime() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT, EIGHT.plusHours(24), true);
        List<WorkedPeriod> wholeGuard = List.of(new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusHours(24))));
        assertEquals(List.of(), NINE_HOURS.of(List.of(guard), wholeGuard));
        assertEquals(Duration.ZERO, NINE_HOURS.excessOf(List.of(guard), wholeGuard));
    }

    @Test
    void periodWithoutExitIsNotCountedYet() {
        List<WorkedPeriod> open = List.of(new WorkedPeriod(EIGHT, Optional.empty()));
        assertEquals(List.of(), NINE_HOURS.of(List.of(), open));
        assertEquals(Duration.ZERO, NINE_HOURS.excessOf(List.of(), open));
    }
}
