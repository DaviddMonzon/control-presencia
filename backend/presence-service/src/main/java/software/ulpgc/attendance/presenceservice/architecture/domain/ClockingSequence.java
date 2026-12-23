package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.MISSING_ENTRY;

public record ClockingSequence(List<Clocking> clockings) {
    private static final Duration EARLIEST_ENTRY = Duration.ofHours(2);

    public ClockingSequence {
        if (clockings == null) throw new IllegalArgumentException("Missing clockings");
        clockings = clockings.stream().sorted(Comparator.comparing(Clocking::time)).toList();
    }

    public List<WorkedPeriod> workedOn(LocalDate date, List<ScheduledPeriod> scheduled) {
        return workedPeriods().stream().filter(period -> belongsTo(period, date, scheduled)).toList();
    }

    public List<Incident> missingEntriesOn(LocalDate date) {
        return indexes().filter(this::isExitWithoutEntry).mapToObj(clockings::get)
                .filter(clocking -> clocking.time().toLocalDate().equals(date))
                .map(clocking -> new Incident(MISSING_ENTRY, clocking.time())).toList();
    }

    public boolean isEmptyOn(LocalDate date) {
        return workedOn(date, List.of()).isEmpty() && missingEntriesOn(date).isEmpty();
    }

    private List<WorkedPeriod> workedPeriods() {
        return indexes().filter(index -> clockings.get(index).isIn())
                .mapToObj(index -> new WorkedPeriod(clockings.get(index).time(), exitAfter(index))).toList();
    }

    private static boolean belongsTo(WorkedPeriod period, LocalDate date, List<ScheduledPeriod> scheduled) {
        return scheduled.stream().filter(period::overlaps).filter(each -> !isTooEarly(period, each)).min(Comparator.comparing(ScheduledPeriod::start))
                .map(first -> first.startsOn(date)).orElse(period.startsOn(date));
    }

    private static boolean isTooEarly(WorkedPeriod period, ScheduledPeriod scheduled) {
        return period.isOpen() && scheduled.start().toLocalDate().isAfter(period.start().toLocalDate())
                && period.start().plus(EARLIEST_ENTRY).isBefore(scheduled.start());
    }

    private Optional<LocalDateTime> exitAfter(int index) {
        return Optional.of(index + 1).filter(next -> next < clockings.size()).map(clockings::get)
                .filter(next -> !next.isIn()).map(Clocking::time);
    }

    private boolean isExitWithoutEntry(int index) {
        return !clockings.get(index).isIn() && (index == 0 || !clockings.get(index - 1).isIn());
    }

    private IntStream indexes() {
        return IntStream.range(0, clockings.size());
    }
}
