package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Shift;

import static software.ulpgc.attendance.schedule.infrastructure.adapters.dtos.Fields.required;

public record ShiftDto(String name, TimeSlotDto slot) {
    public static ShiftDto from(Shift shift) {
        return new ShiftDto(shift.name(), TimeSlotDto.from(shift.slot()));
    }

    public Shift toShift() {
        return new Shift(name, required(slot, "slot").toTimeSlot());
    }
}
