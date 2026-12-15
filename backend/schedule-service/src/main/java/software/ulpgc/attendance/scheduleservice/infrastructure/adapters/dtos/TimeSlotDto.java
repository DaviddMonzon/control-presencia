package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

public record TimeSlotDto(String start, String length) {
    public static TimeSlotDto from(TimeSlot slot) {
        return new TimeSlotDto(slot.start().toString(), slot.length().toString());
    }

    public TimeSlot toTimeSlot() {
        return new TimeSlot(LocalTime.parse(required(start, "start")), Duration.parse(required(length, "length")));
    }
}
