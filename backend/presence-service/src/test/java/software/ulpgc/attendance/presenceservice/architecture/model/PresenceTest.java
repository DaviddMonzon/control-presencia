package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PresenceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private static final LocalDateTime EIGHT = DAY.atTime(8, 0);

    @Test
    void needsAllItsData() {
        assertThrows(IllegalArgumentException.class, () -> new Presence(null, PresenceStatus.PRESENT, Duration.ZERO, Duration.ZERO, Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, null, Duration.ZERO, Duration.ZERO, Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, null, Duration.ZERO, Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, null, Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, Duration.ZERO, null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, Duration.ZERO, Duration.ZERO, null));
    }

    @Test
    void timesCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ofHours(-1), Duration.ZERO, Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, Duration.ofHours(-1), Duration.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, Duration.ZERO, Duration.ofHours(-1), List.of()));
    }

    @Test
    void incidentsCannotBeChangedFromOutside() {
        List<Incident> incidents = new ArrayList<>();
        Presence presence = new Presence(DAY, PresenceStatus.PRESENT, Duration.ZERO, Duration.ZERO, Duration.ZERO, incidents);
        incidents.add(new Incident(IncidentType.ABSENCE, EIGHT));
        assertTrue(presence.incidents().isEmpty());
    }

    @Test
    void incidentsAreSortedByTime() {
        Incident late = new Incident(IncidentType.LATE_ARRIVAL, EIGHT.plusMinutes(10));
        Incident missingEntry = new Incident(IncidentType.MISSING_ENTRY, EIGHT.plusHours(7));
        Presence presence = new Presence(DAY, PresenceStatus.INCIDENT, Duration.ZERO, Duration.ZERO, Duration.ZERO, List.of(missingEntry, late));
        assertEquals(List.of(late, missingEntry), presence.incidents());
    }

    @Test
    void addsUpScheduledAndWorkedTime() {
        Presence presence = Presence.of(DAY,
                List.of(new ScheduledPeriod(EIGHT, EIGHT.plusHours(4)), new ScheduledPeriod(EIGHT.plusHours(8), EIGHT.plusHours(12))),
                List.of(new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusHours(4))), new WorkedPeriod(EIGHT.plusHours(8), Optional.of(EIGHT.plusHours(11)))), Duration.ZERO,
                List.of(new Incident(IncidentType.EARLY_DEPARTURE, EIGHT.plusHours(11))), EIGHT.plusDays(1));
        assertEquals(Duration.ofHours(8), presence.scheduled());
        assertEquals(Duration.ofHours(7), presence.worked());
        assertEquals(Duration.ofHours(-1), presence.deviation());
        assertEquals(PresenceStatus.INCIDENT, presence.status());
    }

    @Test
    void dayWithNothingScheduledNorWorkedIsADayOff() {
        Presence presence = Presence.of(DAY, List.of(), List.of(), Duration.ZERO, List.of(), EIGHT.plusDays(1));
        assertEquals(PresenceStatus.DAY_OFF, presence.status());
        assertEquals(Duration.ZERO, presence.deviation());
    }

    @Test
    void dayInProgressCountsOnlyUntilNow() {
        Presence presence = Presence.of(DAY, List.of(new ScheduledPeriod(EIGHT, EIGHT.plusHours(7))),
                List.of(new WorkedPeriod(EIGHT.plusMinutes(30), Optional.empty())), Duration.ZERO, List.of(), EIGHT.plusHours(3));
        assertEquals(Duration.ofHours(3), presence.scheduled());
        assertEquals(Duration.ofMinutes(150), presence.worked());
    }

    @Test
    void periodWithAMissingExitAddsNoWorkedTime() {
        Presence presence = Presence.of(DAY, List.of(new ScheduledPeriod(EIGHT, EIGHT.plusHours(7))),
                List.of(new WorkedPeriod(EIGHT, Optional.empty())), Duration.ZERO, List.of(new Incident(IncidentType.MISSING_EXIT, EIGHT)), EIGHT.plusDays(1));
        assertEquals(Duration.ZERO, presence.worked());
    }

    @Test
    void keepsTheOvertimeOfTheDay() {
        Presence presence = Presence.of(DAY, List.of(new ScheduledPeriod(EIGHT, EIGHT.plusHours(7))),
                List.of(new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusHours(11)))), Duration.ofHours(2), List.of(), EIGHT.plusDays(1));
        assertEquals(Duration.ofHours(2), presence.overtime());
    }
}
