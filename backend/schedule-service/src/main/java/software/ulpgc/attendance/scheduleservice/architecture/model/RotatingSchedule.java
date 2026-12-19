package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record RotatingSchedule(String name, LocalDate start, List<Optional<Shift>> rotation) implements Schedule {
    public RotatingSchedule {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
        name = name.strip();
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (rotation == null || rotation.isEmpty()) throw new IllegalArgumentException("Missing rotation");
        if (rotation.stream().allMatch(Optional::isEmpty)) throw new IllegalArgumentException("No working days");
        rotation = List.copyOf(rotation);
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return rotation.get(cycle().dayOf(date)).map(shift -> List.of(shift.slot().on(date, shift.name()))).orElse(List.of());
    }

    private Cycle cycle() {
        return new Cycle(start, rotation.size());
    }
}
