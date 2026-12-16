package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalTime;
import java.util.function.Function;

public record SlotStep<T>(Function<TimeSlot, T> next) {
    public LengthStep<T> at(int hour, int minute) {
        return new LengthStep<>(LocalTime.of(hour, minute), next);
    }
}
