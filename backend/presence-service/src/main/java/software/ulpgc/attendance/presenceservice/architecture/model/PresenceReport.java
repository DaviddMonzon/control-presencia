package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public record PresenceReport(List<Presence> days) {
    public PresenceReport {
        if (days == null) throw new IllegalArgumentException("Missing days");
        days = List.copyOf(days);
    }

    public Duration scheduled() {
        return total(Presence::scheduled);
    }

    public Duration worked() {
        return total(Presence::worked);
    }

    public Duration overtime() {
        return total(Presence::overtime);
    }

    public Duration deviation() {
        return worked().minus(scheduled());
    }

    public List<Incident> incidents() {
        return days.stream().flatMap(day -> day.incidents().stream()).toList();
    }

    private Duration total(Function<Presence, Duration> time) {
        return days.stream().map(time).reduce(Duration.ZERO, Duration::plus);
    }
}
