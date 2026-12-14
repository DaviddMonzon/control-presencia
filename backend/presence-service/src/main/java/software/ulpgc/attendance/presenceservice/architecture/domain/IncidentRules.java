package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;

public record IncidentRules(Duration tolerance, LocalDateTime now) {
    private static final Duration LONGEST_PERIOD = Duration.ofHours(24);

    public IncidentRules {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return Stream.of(scheduled.stream().flatMap(period -> of(period, overlapping(worked, period))),
                worked.stream().filter(period -> isUnscheduled(period, scheduled)).map(period -> new Incident(UNSCHEDULED_WORK, period.start())),
                worked.stream().filter(period -> isMissingExit(period, scheduled)).map(period -> new Incident(MISSING_EXIT, period.start())))
                .flatMap(incidents -> incidents).sorted(Comparator.comparing(Incident::time)).toList();
    }

    private Stream<Incident> of(ScheduledPeriod period, List<WorkedPeriod> worked) {
        if (!passed(period.start())) return Stream.empty();
        if (worked.isEmpty()) return Stream.of(new Incident(ABSENCE, period.start()));
        return Stream.of(lateArrival(period, worked), earlyDeparture(period, worked)).flatMap(Optional::stream);
    }

    private Optional<Incident> lateArrival(ScheduledPeriod period, List<WorkedPeriod> worked) {
        LocalDateTime arrival = worked.getFirst().start();
        return Optional.of(arrival).filter(time -> time.isAfter(period.start().plus(tolerance))).map(time -> new Incident(LATE_ARRIVAL, time));
    }

    private Optional<Incident> earlyDeparture(ScheduledPeriod period, List<WorkedPeriod> worked) {
        return worked.getLast().end().filter(time -> now.isAfter(period.end()))
                .filter(time -> time.isBefore(period.end().minus(tolerance))).map(time -> new Incident(EARLY_DEPARTURE, time));
    }

    private boolean isMissingExit(WorkedPeriod period, List<ScheduledPeriod> scheduled) {
        return period.isOpen() && passed(scheduled.stream().filter(period::overlaps).map(ScheduledPeriod::end)
                .max(Comparator.naturalOrder()).orElse(period.start().plus(LONGEST_PERIOD)));
    }

    private static boolean isUnscheduled(WorkedPeriod period, List<ScheduledPeriod> scheduled) {
        return scheduled.stream().noneMatch(period::overlaps);
    }

    private static List<WorkedPeriod> overlapping(List<WorkedPeriod> worked, ScheduledPeriod period) {
        return worked.stream().filter(each -> each.overlaps(period)).sorted(Comparator.comparing(WorkedPeriod::start)).toList();
    }

    private boolean passed(LocalDateTime time) {
        return now.isAfter(time.plus(tolerance));
    }
}
