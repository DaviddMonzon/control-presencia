package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.Shift;

import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

public record ShiftDto(String name, TimeSlotDto slot) {
    public static ShiftDto from(Shift shift) {
        return new ShiftDto(shift.name(), TimeSlotDto.from(shift.slot()));
    }

    public Shift toShift() {
        return new Shift(name, required(slot, "slot").toTimeSlot());
    }
}
