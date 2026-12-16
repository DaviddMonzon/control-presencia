package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record RotationStep(String name, LocalDate start, List<Optional<Shift>> rotation) {
    public SlotStep<RotationStep> shift(String shiftName) {
        return new SlotStep<>(slot -> then(Optional.of(new Shift(shiftName, slot))));
    }

    public RotationStep dayOff() {
        return then(Optional.empty());
    }

    public RotatingSchedule repeat() {
        return new RotatingSchedule(name, start, rotation);
    }

    private RotationStep then(Optional<Shift> day) {
        return new RotationStep(name, start, Stream.concat(rotation.stream(), Stream.of(day)).toList());
    }
}
