package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public record PresenceCells(String status, boolean wrong, boolean off, String scheduled, String worked, String deviation, Bar bar, List<String> incidents) {
    private static final Set<PresenceStatus> WRONG = Set.of(PresenceStatus.ABSENT, PresenceStatus.INCIDENT, PresenceStatus.LATE);
    private static final Set<PresenceStatus> UNFINISHED = Set.of(PresenceStatus.PENDING_EXIT, PresenceStatus.EXPECTED, PresenceStatus.DAY_OFF);

    public static PresenceCells of(Presence presence, Duration scale) {
        return new PresenceCells(SpanishText.of(presence.status()), WRONG.contains(presence.status()), presence.is(PresenceStatus.DAY_OFF),
                Hours.of(presence.scheduled()), Hours.of(presence.worked()),
                UNFINISHED.contains(presence.status()) ? "—" : Hours.difference(presence.worked(), presence.scheduled()), Bar.of(presence, scale),
                presence.incidents().stream().map(SpanishText::of).distinct().toList());
    }
}
