package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.*;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RetrievePresenceUseCaseTest {
    static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);
    static final Clock NEXT_WEEK = Clock.fixed(MONDAY.plusDays(7).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    static final Employment HIRED = new Employment(MONDAY.minusYears(1), Optional.empty());
    static final Employment FORMER = new Employment(MONDAY.minusYears(1), Optional.of(MONDAY.minusDays(1)));
    static final List<ScheduledPeriod> NIGHTS = List.of(night(MONDAY.minusDays(1)), night(MONDAY), night(MONDAY.plusDays(1)));
    static final List<Clocking> CLOCKINGS = List.of(Clocking.in(MONDAY.atTime(22, 10)), Clocking.out(MONDAY.plusDays(1).atTime(6, 0)));

    static final List<Clocking> LONG_DAY_AND_SHORT_REST = List.of(Clocking.in(MONDAY.atTime(8, 0)), Clocking.out(MONDAY.atTime(19, 0)),
            Clocking.in(MONDAY.plusDays(1).atTime(6, 0)), Clocking.out(MONDAY.plusDays(1).atTime(14, 0)));
    static final List<ScheduledPeriod> GUARDS = List.of(guard(MONDAY.minusDays(1)), guard(MONDAY));
    static final List<ScheduledPeriod> MORNINGS = List.of(morning(MONDAY.minusDays(1)), morning(MONDAY), morning(MONDAY.plusDays(1)), morning(MONDAY.plusDays(2)));

    static ScheduledPeriod morning(LocalDate date) {
        return new ScheduledPeriod(date.atTime(8, 0), date.atTime(15, 0));
    }

    static ScheduledPeriod guard(LocalDate date) {
        return new ScheduledPeriod(date.atTime(8, 0), date.plusDays(1).atTime(8, 0), true);
    }

    static ScheduledPeriod night(LocalDate date) {
        return new ScheduledPeriod(date.atTime(22, 0), date.plusDays(1).atTime(6, 0));
    }

    static RetrievePresenceUseCase useCase(Clock clock) {
        return useCase(clock, WorkingTimeLimits.statutory());
    }

    static RetrievePresenceUseCase useCase(Clock clock, WorkingTimeLimits limits) {
        return useCase(clock, limits, new FakeEmployeeGateway(Map.of("E-001", HIRED, "E-002", HIRED, "E-003", FORMER, "E-004", HIRED, "E-005", HIRED, "E-006", HIRED, "E-007", HIRED, "E-008", HIRED)));
    }

    static RetrievePresenceUseCase useCase(Clock clock, WorkingTimeLimits limits, EmployeeGateway employees) {
        return new RetrievePresenceUseCase(employees,
                new FakeAssignmentGateway(Map.of("E-001", "night", "E-003", "night", "E-004", "office", "E-005", "deleted", "E-006", "office", "E-007", "guard")),
                new FakeScheduleGateway(Map.of("night", NIGHTS, "office", MORNINGS, "guard", GUARDS)),
                new FakeClockingGateway(Map.of("E-001", CLOCKINGS, "E-004", List.of(Clocking.in(MONDAY.atTime(8, 0))),
                        "E-006", LONG_DAY_AND_SHORT_REST, "E-007", List.of(Clocking.in(MONDAY.atTime(8, 0)), Clocking.out(MONDAY.plusDays(1).atTime(8, 0)),
                                Clocking.in(MONDAY.plusDays(1).atTime(14, 0)), Clocking.out(MONDAY.plusDays(1).atTime(18, 0))),
                        "E-008", List.of(Clocking.in(MONDAY.atTime(9, 0)), Clocking.out(MONDAY.atTime(13, 0)), Clocking.out(MONDAY.plusDays(1).atTime(13, 0))))),
                Duration.ofMinutes(5), limits, clock);
    }

    @Test
    void nightShiftIsCountedOnTheDayItStarts() {
        Presence presence = useCase(NEXT_WEEK).execute("E-001", MONDAY);
        assertEquals(PresenceStatus.LATE, presence.status());
        assertEquals(Duration.ofHours(8), presence.scheduled());
        assertEquals(Duration.ofMinutes(470), presence.worked());
        assertEquals(List.of(new Incident(IncidentType.LATE_ARRIVAL, MONDAY.atTime(22, 10))), presence.incidents());
    }

    @Test
    void scheduledNightWithoutClockingsIsAnAbsence() {
        Presence presence = useCase(NEXT_WEEK).execute("E-001", MONDAY.plusDays(1));
        assertEquals(PresenceStatus.ABSENT, presence.status());
        assertEquals(Duration.ofHours(-8), presence.deviation());
    }

    @Test
    void nightNotStartedYetHasNoIncidents() {
        Clock tuesdayMorning = Clock.fixed(MONDAY.plusDays(1).atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        assertEquals(List.of(), useCase(tuesdayMorning).execute("E-001", MONDAY.plusDays(1)).incidents());
        assertEquals(PresenceStatus.EXPECTED, useCase(tuesdayMorning).execute("E-001", MONDAY.plusDays(1)).status());
    }

    @Test
    void forgottenExitIsPendingOnlyOnItsOwnDay() {
        Presence monday = useCase(NEXT_WEEK).execute("E-004", MONDAY);
        Presence tuesday = useCase(NEXT_WEEK).execute("E-004", MONDAY.plusDays(1));
        assertEquals(PresenceStatus.PENDING_EXIT, monday.status());
        assertEquals(List.of(new Incident(IncidentType.MISSING_EXIT, MONDAY.atTime(8, 0))), monday.incidents());
        assertEquals(PresenceStatus.ABSENT, tuesday.status());
        assertEquals(List.of(new Incident(IncidentType.ABSENCE, MONDAY.plusDays(1).atTime(8, 0))), tuesday.incidents());
    }

    @Test
    void toleranceCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new RetrievePresenceUseCase(null, null, null, null, Duration.ofMinutes(-5), WorkingTimeLimits.statutory(), NEXT_WEEK));
    }

    @Test
    void futureDatesAreRejected() {
        assertThrows(FutureDateException.class, () -> useCase(NEXT_WEEK).execute("E-001", MONDAY.plusDays(8)));
    }

    @Test
    void unknownEmployeeIsReported() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase(NEXT_WEEK).execute("E-999", MONDAY));
    }

    @Test
    void employeeNotWorkingThereOnThatDateIsReported() {
        assertThrows(InactiveEmployeeException.class, () -> useCase(NEXT_WEEK).execute("E-003", MONDAY));
    }

    @Test
    void employeeWithoutScheduleIsReported() {
        assertThrows(ScheduleNotAssignedException.class, () -> useCase(NEXT_WEEK).execute("E-002", MONDAY));
    }

    @Test
    void clockingsWithoutScheduleAreUnscheduledWork() {
        Presence presence = useCase(NEXT_WEEK).execute("E-008", MONDAY);
        assertEquals(PresenceStatus.INCIDENT, presence.status());
        assertEquals(Duration.ZERO, presence.scheduled());
        assertEquals(Duration.ofHours(4), presence.worked());
        assertEquals(List.of(new Incident(IncidentType.UNSCHEDULED_WORK, MONDAY.atTime(9, 0))), presence.incidents());
    }

    @Test
    void exitWithoutEntryNorScheduleIsReportedOnItsDay() {
        assertEquals(List.of(new Incident(IncidentType.MISSING_ENTRY, MONDAY.plusDays(1).atTime(13, 0))),
                useCase(NEXT_WEEK).execute("E-008", MONDAY.plusDays(1)).incidents());
        assertThrows(ScheduleNotAssignedException.class, () -> useCase(NEXT_WEEK).execute("E-008", MONDAY.plusDays(2)));
    }

    @Test
    void dayInProgressIsMeasuredUntilNow() {
        Clock mondayAtTen = Clock.fixed(MONDAY.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        Presence presence = useCase(mondayAtTen).execute("E-004", MONDAY);
        assertEquals(PresenceStatus.PRESENT, presence.status());
        assertEquals(Duration.ofHours(2), presence.scheduled());
        assertEquals(Duration.ofHours(2), presence.worked());
    }

    @Test
    void forgottenExitAddsNoWorkedTime() {
        assertEquals(Duration.ZERO, useCase(NEXT_WEEK).execute("E-004", MONDAY).worked());
    }

    @Test
    void assignedScheduleThatDoesNotExistIsReported() {
        assertThrows(AssignedScheduleNotFoundException.class, () -> useCase(NEXT_WEEK).execute("E-005", MONDAY));
    }

    @Test
    void longDayHasOvertime() {
        Presence presence = useCase(NEXT_WEEK).execute("E-006", MONDAY);
        assertEquals(Duration.ofHours(2), presence.overtime());
        assertEquals(List.of(new Incident(IncidentType.OVERTIME, MONDAY.atTime(19, 0))), presence.incidents());
        assertEquals(PresenceStatus.INCIDENT, presence.status());
    }

    @Test
    void entryTooSoonAfterTheLastExitIsAShortRest() {
        assertTrue(useCase(NEXT_WEEK).execute("E-006", MONDAY.plusDays(1)).incidents()
                .contains(new Incident(IncidentType.SHORT_REST, MONDAY.plusDays(1).atTime(6, 0))));
    }

    @Test
    void wholeGuardIsWorkedTimeWithoutOvertime() {
        Presence presence = useCase(NEXT_WEEK).execute("E-007", MONDAY);
        assertEquals(Duration.ofHours(24), presence.worked());
        assertEquals(Duration.ZERO, presence.overtime());
        assertEquals(List.of(), presence.incidents());
    }

    @Test
    void restAfterAGuardIsCountedFromItsExitTheNextDay() {
        assertTrue(useCase(NEXT_WEEK).execute("E-007", MONDAY.plusDays(1)).incidents()
                .contains(new Incident(IncidentType.SHORT_REST, MONDAY.plusDays(1).atTime(14, 0))));
    }

    @Test
    void missingBreakIsOnlyCheckedWhenBreaksAreClocked() {
        Presence presence = useCase(NEXT_WEEK, WorkingTimeLimits.statutory().withClockedBreaks()).execute("E-006", MONDAY);
        assertTrue(presence.incidents().contains(new Incident(IncidentType.MISSING_BREAK, MONDAY.atTime(19, 0))));
    }

    @Test
    void dayInProgressIsMeasuredInWholeSeconds() {
        Clock mondayAtTenAndAHalfSecond = Clock.fixed(MONDAY.atTime(10, 0, 30, 500_000_000).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        Presence presence = useCase(mondayAtTenAndAHalfSecond).execute("E-004", MONDAY);
        assertEquals(Duration.parse("PT2H30S"), presence.scheduled());
        assertEquals(Duration.parse("PT2H30S"), presence.worked());
    }

    @Test
    void missedGuardIsAnAbsenceOfItsWholeLength() {
        Presence sunday = useCase(NEXT_WEEK).execute("E-007", MONDAY.minusDays(1));
        assertEquals(PresenceStatus.ABSENT, sunday.status());
        assertEquals(Duration.ofHours(24), sunday.scheduled());
    }
}
