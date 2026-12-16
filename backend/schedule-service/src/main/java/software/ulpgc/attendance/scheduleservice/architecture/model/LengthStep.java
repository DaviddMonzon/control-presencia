package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.Duration;
import java.time.LocalTime;
import java.util.function.Function;

public record LengthStep<T>(LocalTime start, Function<TimeSlot, T> next) {
    public T lasting(Duration length) {
        return next.apply(new TimeSlot(start, length));
    }
}
