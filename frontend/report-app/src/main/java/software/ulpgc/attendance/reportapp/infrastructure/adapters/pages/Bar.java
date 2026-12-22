package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Presence;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public record Bar(long scheduled, long worked) {
    private static final long WIDTH = 140;
    private static final Duration SHORTEST_SCALE = Duration.ofHours(10);

    public static Duration scaleOf(List<Presence> presences) {
        return presences.stream().flatMap(presence -> Stream.of(presence.scheduled(), presence.worked())).max(Comparator.naturalOrder())
                .filter(longest -> longest.compareTo(SHORTEST_SCALE) > 0).orElse(SHORTEST_SCALE);
    }

    public static Bar of(Presence presence, Duration scale) {
        return new Bar(width(presence.scheduled(), scale), width(presence.worked(), scale));
    }

    private static long width(Duration duration, Duration scale) {
        return duration.toMinutes() * WIDTH / scale.toMinutes();
    }
}
