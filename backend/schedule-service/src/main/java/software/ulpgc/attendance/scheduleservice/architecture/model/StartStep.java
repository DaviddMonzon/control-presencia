package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.function.Function;

public record StartStep<T>(Function<LocalDate, T> next) {
    public T from(LocalDate start) {
        return next.apply(start);
    }
}
