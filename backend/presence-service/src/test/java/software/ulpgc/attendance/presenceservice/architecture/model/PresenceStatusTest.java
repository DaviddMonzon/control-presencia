package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.PresenceStatus.*;

class PresenceStatusTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 14, 8, 0);

    private static Incident incident(IncidentType type) {
        return new Incident(type, TIME);
    }

    @Test
    void missingExitPrevailsOverEverything() {
        assertEquals(PENDING_EXIT, PresenceStatus.of(true, true, List.of(incident(LATE_ARRIVAL), incident(MISSING_EXIT))));
    }

    @Test
    void scheduledDayWithoutWorkIsAbsent() {
        assertEquals(ABSENT, PresenceStatus.of(true, false, List.of(incident(ABSENCE))));
    }

    @Test
    void scheduledDayNotStartedYetIsExpected() {
        assertEquals(EXPECTED, PresenceStatus.of(true, false, List.of()));
    }

    @Test
    void unscheduledDayWithoutWorkIsADayOff() {
        assertEquals(DAY_OFF, PresenceStatus.of(false, false, List.of()));
    }

    @Test
    void workWithoutIncidentsIsPresent() {
        assertEquals(PRESENT, PresenceStatus.of(true, true, List.of()));
    }

    @Test
    void onlyLateArrivalsAreLate() {
        assertEquals(LATE, PresenceStatus.of(true, true, List.of(incident(LATE_ARRIVAL))));
    }

    @Test
    void anyOtherIncidentIsAnIncident() {
        assertEquals(INCIDENT, PresenceStatus.of(true, true, List.of(incident(LATE_ARRIVAL), incident(EARLY_DEPARTURE))));
        assertEquals(INCIDENT, PresenceStatus.of(false, true, List.of(incident(UNSCHEDULED_WORK))));
        assertEquals(INCIDENT, PresenceStatus.of(true, false, List.of(incident(MISSING_ENTRY))));
    }
}
