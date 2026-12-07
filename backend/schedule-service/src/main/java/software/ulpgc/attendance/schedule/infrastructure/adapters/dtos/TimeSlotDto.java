package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlotDto(String start, String length) {
    public static TimeSlotDto from(TimeSlot slot) {
        return new TimeSlotDto(slot.start().toString(), slot.length().toString());
    }

    public TimeSlot toTimeSlot() {
        return new TimeSlot(LocalTime.parse(start), Duration.parse(length));
    }
}
