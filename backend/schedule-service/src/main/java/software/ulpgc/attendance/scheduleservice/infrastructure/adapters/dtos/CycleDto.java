package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.Cycle;

import java.time.LocalDate;

import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

public record CycleDto(String start, int length) {
    public static CycleDto from(Cycle cycle) {
        return new CycleDto(cycle.start().toString(), cycle.length());
    }

    public Cycle toCycle() {
        return new Cycle(LocalDate.parse(required(start, "start")), length);
    }
}
