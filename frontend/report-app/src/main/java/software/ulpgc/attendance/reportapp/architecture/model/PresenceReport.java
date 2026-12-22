package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.Duration;
import java.util.List;

public record PresenceReport(Duration scheduled, Duration worked, Duration overtime, Duration deviation, List<Presence> days) {
    public Duration missedByAbsence() {
        return days.stream().filter(day -> day.is(PresenceStatus.ABSENT)).map(Presence::scheduled).reduce(Duration.ZERO, Duration::plus);
    }

    public long workedDays() {
        return days.stream().filter(day -> day.worked().isPositive()).count();
    }
}
