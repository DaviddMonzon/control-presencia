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
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.ABSENCE;

class AbsenceRuleTest {
    private static final Duration TOLERANCE = Duration.ofMinutes(5);
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));
    private static final LocalDateTime NEXT_DAY = EIGHT.plusDays(1);

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }

    @Test
    void needsAValidToleranceAndTheCurrentTime() {
        assertThrows(IllegalArgumentException.class, () -> new AbsenceRule(null, EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new AbsenceRule(Duration.ofMinutes(-1), EIGHT));
        assertThrows(IllegalArgumentException.class, () -> new AbsenceRule(TOLERANCE, null));
    }

    @Test
    void scheduledPeriodWithoutWorkIsAnAbsence() {
        assertEquals(List.of(new Incident(ABSENCE, EIGHT)), new AbsenceRule(TOLERANCE, NEXT_DAY).of(List.of(MORNING), List.of()));
    }

    @Test
    void absenceIsOnlyKnownOnceTheToleranceHasPassed() {
        assertEquals(List.of(), new AbsenceRule(TOLERANCE, EIGHT.plusMinutes(5)).of(List.of(MORNING), List.of()));
        assertEquals(1, new AbsenceRule(TOLERANCE, EIGHT.plusMinutes(6)).of(List.of(MORNING), List.of()).size());
    }

    @Test
    void anyWorkDuringThePeriodIsNotAnAbsence() {
        assertEquals(List.of(), new AbsenceRule(TOLERANCE, NEXT_DAY).of(List.of(MORNING), List.of(worked(EIGHT.plusHours(6), null))));
    }

    @Test
    void workOutsideThePeriodDoesNotCount() {
        assertEquals(1, new AbsenceRule(TOLERANCE, NEXT_DAY).of(List.of(MORNING), List.of(worked(EIGHT.plusHours(8), EIGHT.plusHours(9)))).size());
    }

    @Test
    void guardIsOfPhysicalPresenceSoAGuardWithoutWorkIsAnAbsence() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT, NEXT_DAY, true);
        assertEquals(List.of(new Incident(ABSENCE, EIGHT)), new AbsenceRule(TOLERANCE, NEXT_DAY).of(List.of(guard), List.of()));
    }
}
