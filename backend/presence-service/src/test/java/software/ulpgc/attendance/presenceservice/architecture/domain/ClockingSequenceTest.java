package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.presenceservice.architecture.model.ClockingType.OUT;

class ClockingSequenceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private static final LocalDateTime EIGHT = DAY.atTime(8, 0);
    private static final ScheduledPeriod NIGHT_BEFORE = new ScheduledPeriod(DAY.minusDays(1).atTime(22, 0), DAY.atTime(6, 0));

    private static Clocking clocking(LocalDateTime time, ClockingType type) {
        return new Clocking(time, type);
    }

    private static WorkedPeriod worked(LocalDateTime start, LocalDateTime end) {
        return new WorkedPeriod(start, Optional.ofNullable(end));
    }

    @Test
    void needsItsClockings() {
        assertThrows(IllegalArgumentException.class, () -> new ClockingSequence(null));
    }

    @Test
    void pairsEachEntryWithTheFollowingExitWhateverTheirOrder() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT.plusHours(7), OUT), clocking(EIGHT, IN)));
        assertEquals(List.of(worked(EIGHT, EIGHT.plusHours(7))), sequence.workedOn(DAY, List.of()));
    }

    @Test
    void entryWithoutExitIsAnOpenPeriod() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT, IN), clocking(EIGHT.plusHours(14), IN)));
        assertEquals(List.of(worked(EIGHT, null), worked(EIGHT.plusHours(14), null)), sequence.workedOn(DAY, List.of()));
    }

    @Test
    void nightWorkBelongsToTheDayItsScheduledPeriodStarts() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(NIGHT_BEFORE.start(), IN), clocking(NIGHT_BEFORE.end(), OUT)));
        assertEquals(List.of(), sequence.workedOn(DAY, List.of(NIGHT_BEFORE)));
        assertEquals(List.of(worked(NIGHT_BEFORE.start(), NIGHT_BEFORE.end())), sequence.workedOn(DAY.minusDays(1), List.of(NIGHT_BEFORE)));
    }

    @Test
    void openPeriodBelongsOnlyToTheFirstScheduledPeriodItOverlaps() {
        List<ScheduledPeriod> mornings = List.of(new ScheduledPeriod(EIGHT, EIGHT.plusHours(7)),
                new ScheduledPeriod(EIGHT.plusDays(1), EIGHT.plusDays(1).plusHours(7)));
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT, IN)));
        assertEquals(List.of(worked(EIGHT, null)), sequence.workedOn(DAY, mornings));
        assertEquals(List.of(), sequence.workedOn(DAY.plusDays(1), mornings));
    }

    @Test
    void openEntryLongBeforeTheNextWorkdayBelongsToTheDayItStarts() {
        List<ScheduledPeriod> tomorrow = List.of(new ScheduledPeriod(EIGHT.plusDays(1), EIGHT.plusDays(1).plusHours(7)));
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT.plusHours(12), IN)));
        assertEquals(List.of(worked(EIGHT.plusHours(12), null)), sequence.workedOn(DAY, tomorrow));
        assertEquals(List.of(), sequence.workedOn(DAY.plusDays(1), tomorrow));
    }

    @Test
    void openEntryJustBeforeMidnightBelongsToTheShiftThatStartsAfterIt() {
        LocalDateTime midnight = DAY.plusDays(1).atStartOfDay();
        List<ScheduledPeriod> tomorrow = List.of(new ScheduledPeriod(midnight, midnight.plusHours(8)));
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(midnight.minusMinutes(10), IN)));
        assertEquals(List.of(), sequence.workedOn(DAY, tomorrow));
        assertEquals(List.of(worked(midnight.minusMinutes(10), null)), sequence.workedOn(DAY.plusDays(1), tomorrow));
    }

    @Test
    void unscheduledWorkBelongsToTheDayItStarts() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT.minusDays(1), IN), clocking(EIGHT.minusDays(1).plusHours(2), OUT)));
        assertEquals(List.of(), sequence.workedOn(DAY, List.of()));
    }

    @Test
    void exitWithoutEntryIsAMissingEntryOnItsDay() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT, IN), clocking(EIGHT.plusHours(7), OUT),
                clocking(EIGHT.plusHours(20), OUT)));
        assertEquals(List.of(), sequence.missingEntriesOn(DAY));
        assertEquals(List.of(new Incident(IncidentType.MISSING_ENTRY, EIGHT.plusHours(20))), sequence.missingEntriesOn(DAY.plusDays(1)));
    }

    @Test
    void firstClockingBeingAnExitIsAMissingEntry() {
        ClockingSequence sequence = new ClockingSequence(List.of(clocking(EIGHT, OUT)));
        assertEquals(List.of(new Incident(IncidentType.MISSING_ENTRY, EIGHT)), sequence.missingEntriesOn(DAY));
        assertEquals(List.of(), sequence.workedOn(DAY, List.of()));
    }
}
