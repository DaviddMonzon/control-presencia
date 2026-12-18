package software.ulpgc.attendance.presenceservice.architecture.domain;

import java.time.Duration;

public record WorkingTimeLimits(Duration minRest, Duration maxDailyWork, Duration breakAfter, Duration minBreak, boolean clockedBreaks) {
    public WorkingTimeLimits {
        if (isInvalid(minRest)) throw new IllegalArgumentException("Invalid minimum rest: " + minRest);
        if (isInvalid(maxDailyWork)) throw new IllegalArgumentException("Invalid maximum daily work: " + maxDailyWork);
        if (isInvalid(breakAfter)) throw new IllegalArgumentException("Invalid work before a break: " + breakAfter);
        if (isInvalid(minBreak)) throw new IllegalArgumentException("Invalid minimum break: " + minBreak);
        if (minBreak.compareTo(breakAfter) >= 0) throw new IllegalArgumentException("Break not shorter than the work before it: " + minBreak);
    }

    public static WorkingTimeLimits statutory() {
        return new WorkingTimeLimits(Duration.ofHours(12), Duration.ofHours(9), Duration.ofHours(6), Duration.ofMinutes(15), false);
    }

    public WorkingTimeLimits withClockedBreaks() {
        return new WorkingTimeLimits(minRest, maxDailyWork, breakAfter, minBreak, true);
    }

    private static boolean isInvalid(Duration duration) {
        return duration == null || !duration.isPositive();
    }
}
