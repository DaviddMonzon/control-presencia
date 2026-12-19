package software.ulpgc.attendance.clockingservice.architecture.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.SECONDS;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

public record Clocking(String employee, LocalDateTime time, ClockingType type, ClockingOrigin origin) {
    private static final Duration MINIMUM_REST = Duration.ofHours(12);

    public Clocking {
        if (employee == null || employee.isBlank()) throw new IllegalArgumentException("Missing employee code");
        if (time == null) throw new IllegalArgumentException("Missing time");
        if (type == null) throw new IllegalArgumentException("Missing type");
        if (origin == null) throw new IllegalArgumentException("Missing origin");
        employee = employee.strip();
        time = time.truncatedTo(SECONDS);
    }

    public static Clocking in(String employee, LocalDateTime time, ClockingOrigin origin) {
        return new Clocking(employee, time, IN, origin);
    }

    public static Clocking out(String employee, LocalDateTime time, ClockingOrigin origin) {
        return new Clocking(employee, time, OUT, origin);
    }

    public Clocking by(String code) {
        return new Clocking(code, time, type, origin);
    }

    public boolean isOf(String code) {
        return employee.equalsIgnoreCase(code);
    }

    public boolean isBetween(LocalDateTime from, LocalDateTime to) {
        return !time.isBefore(from) && time.isBefore(to);
    }

    public boolean canFollow(Optional<Clocking> last) {
        return last.map(this::follows).orElse(type == IN);
    }

    public boolean fitsBetween(Optional<Clocking> previous, Optional<Clocking> next) {
        return canFollow(previous) && next.map(later -> later.follows(this)).orElse(true);
    }

    private boolean follows(Clocking last) {
        return time.isAfter(last.time) && (type != last.type || !time.isBefore(last.time.plus(MINIMUM_REST)));
    }
}
