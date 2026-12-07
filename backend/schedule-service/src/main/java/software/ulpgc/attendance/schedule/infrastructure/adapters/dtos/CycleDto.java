package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Cycle;

import java.time.LocalDate;

public record CycleDto(String start, int length) {
    public static CycleDto from(Cycle cycle) {
        return new CycleDto(cycle.start().toString(), cycle.length());
    }

    public Cycle toCycle() {
        return new Cycle(LocalDate.parse(start), length);
    }
}
