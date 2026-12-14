package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public record Presence(LocalDate date, PresenceStatus status, Duration scheduled, Duration worked, List<Incident> incidents) {
    public Presence {
        if (date == null) throw new IllegalArgumentException("Missing date");
        if (status == null) throw new IllegalArgumentException("Missing status");
        if (scheduled == null || scheduled.isNegative()) throw new IllegalArgumentException("Invalid scheduled time");
        if (worked == null || worked.isNegative()) throw new IllegalArgumentException("Invalid worked time");
        if (incidents == null) throw new IllegalArgumentException("Missing incidents");
        incidents = incidents.stream().sorted(Comparator.comparing(Incident::time)).toList();
    }

    public static Presence of(LocalDate date, List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked, List<Incident> incidents) {
        return new Presence(date, PresenceStatus.of(!scheduled.isEmpty(), !worked.isEmpty(), incidents),
                total(scheduled, ScheduledPeriod::length), total(worked, WorkedPeriod::length), incidents);
    }

    private static <T> Duration total(List<T> periods, Function<T, Duration> length) {
        return periods.stream().map(length).reduce(Duration.ZERO, Duration::plus);
    }

    public Duration deviation() {
        return worked.minus(scheduled);
    }
}
