package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.LocalDateTime;

public record Clocking(LocalDateTime time, ClockingType type) {
    public Clocking {
        if (time == null) throw new IllegalArgumentException("Missing time");
        if (type == null) throw new IllegalArgumentException("Missing type");
    }

    public boolean isIn() {
        return type == ClockingType.IN;
    }
}
