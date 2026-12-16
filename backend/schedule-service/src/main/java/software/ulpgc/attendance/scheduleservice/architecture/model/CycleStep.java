package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;

public record CycleStep(String name, LocalDate start) {
    public SlotStep<OnCallSchedule> every(int days) {
        return new SlotStep<>(slot -> new OnCallSchedule(name, new Cycle(start, days), slot));
    }
}
