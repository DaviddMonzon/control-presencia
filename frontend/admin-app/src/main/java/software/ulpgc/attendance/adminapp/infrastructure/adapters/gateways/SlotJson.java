package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

record SlotJson(String start, String length) {
    static SlotJson of(TimeSlot slot) {
        return new SlotJson(slot.start().toString(), slot.length().toString());
    }

    TimeSlot toSlot() {
        return new TimeSlot(LocalTime.parse(start), Duration.parse(length));
    }
}
