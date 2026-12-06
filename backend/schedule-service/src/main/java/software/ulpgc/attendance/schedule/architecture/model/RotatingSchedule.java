package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record RotatingSchedule(String name, LocalDate start, List<Optional<Shift>> rotation) implements Schedule {
    public RotatingSchedule {
        if (name.isBlank()) throw new IllegalArgumentException("Missing name");
        if (rotation.isEmpty()) throw new IllegalArgumentException("Missing rotation");
        rotation = List.copyOf(rotation);
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return rotation.get(cycle().dayOf(date)).map(shift -> List.of(shift.slot().on(date))).orElse(List.of());
    }

    private Cycle cycle() {
        return new Cycle(start, rotation.size());
    }
}
