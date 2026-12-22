package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.adminapp.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

record ScheduleJson(String id, String type, String name, Set<DayOfWeek> days, SlotJson slot, SlotJson morning, SlotJson afternoon,
                    String start, List<ShiftJson> rotation, CycleJson cycle) {
    record CycleJson(String start, int length) {
    }

    static ScheduleJson of(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule s -> new ScheduleJson(null, "continuous", s.name(), s.days(), SlotJson.of(s.slot()), null, null, null, null, null);
            case SplitSchedule s -> new ScheduleJson(null, "split", s.name(), s.days(), null, SlotJson.of(s.first()), SlotJson.of(s.second()), null, null, null);
            case RotatingSchedule s -> new ScheduleJson(null, "rotating", s.name(), null, null, null, null, s.start().toString(), ShiftJson.of(s.rotation()), null);
            case OnCallSchedule s -> new ScheduleJson(null, "on-call", s.name(), null, SlotJson.of(s.slot()), null, null, null, null, new CycleJson(s.start().toString(), s.every()));
        };
    }

    RegisteredSchedule toSchedule() {
        return new RegisteredSchedule(id, switch (type) {
            case "continuous" -> new ContinuousSchedule(name, days, slot.toSlot());
            case "split" -> new SplitSchedule(name, days, morning.toSlot(), afternoon.toSlot());
            case "rotating" -> new RotatingSchedule(name, LocalDate.parse(start), ShiftJson.toRotation(rotation));
            case "on-call" -> new OnCallSchedule(name, LocalDate.parse(cycle.start()), cycle.length(), slot.toSlot());
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        });
    }
}
