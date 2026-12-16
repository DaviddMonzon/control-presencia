package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.DayOfWeek;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record DaysStep<T>(Function<Set<DayOfWeek>, T> next) {
    public T on(DayOfWeek... days) {
        return next.apply(Set.of(days));
    }

    public T between(DayOfWeek first, DayOfWeek last) {
        return next.apply(Stream.iterate(first, day -> day.plus(1)).limit(daysFrom(first, last)).collect(Collectors.toSet()));
    }

    private static long daysFrom(DayOfWeek first, DayOfWeek last) {
        return Math.floorMod(last.getValue() - first.getValue(), 7) + 1;
    }
}
