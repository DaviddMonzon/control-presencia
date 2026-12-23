package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

public record ScheduleDto(String id, String type, String name, List<String> days, TimeSlotDto slot, TimeSlotDto morning,
                          TimeSlotDto afternoon, String start, List<ShiftDto> rotation, CycleDto cycle) {
    public static ScheduleDto from(String id, Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule s -> new ScheduleDto(id, "continuous", s.name(), namesOf(s.days()), TimeSlotDto.from(s.slot()),
                    null, null, null, null, null);
            case SplitSchedule s -> new ScheduleDto(id, "split", s.name(), namesOf(s.days()), null,
                    TimeSlotDto.from(s.morning()), TimeSlotDto.from(s.afternoon()), null, null, null);
            case RotatingSchedule s -> new ScheduleDto(id, "rotating", s.name(), null, null, null, null,
                    s.start().toString(), shiftsOf(s.rotation()), null);
            case OnCallSchedule s -> new ScheduleDto(id, "on-call", s.name(), null, TimeSlotDto.from(s.slot()),
                    null, null, null, null, CycleDto.from(s.cycle()));
        };
    }

    public Schedule toSchedule() {
        return switch (required(type, "type")) {
            case "continuous" -> new ContinuousSchedule(name, daysOf(days), required(slot, "slot").toTimeSlot());
            case "split" -> new SplitSchedule(name, daysOf(days), required(morning, "morning").toTimeSlot(),
                    required(afternoon, "afternoon").toTimeSlot());
            case "rotating" -> new RotatingSchedule(name, LocalDate.parse(required(start, "start")), rotationOf(rotation));
            case "on-call" -> new OnCallSchedule(name, required(cycle, "cycle").toCycle(), required(slot, "slot").toTimeSlot());
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

    private static List<String> namesOf(Set<DayOfWeek> days) {
        return days.stream().sorted().map(DayOfWeek::name).toList();
    }

    private static Set<DayOfWeek> daysOf(List<String> days) {
        return required(days, "days").stream().map(ScheduleDto::dayOf).collect(Collectors.toSet());
    }

    private static DayOfWeek dayOf(String name) {
        return Arrays.stream(DayOfWeek.values()).filter(day -> day.name().equalsIgnoreCase(required(name, "day").strip())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid day: " + name));
    }

    private static List<Optional<Shift>> rotationOf(List<ShiftDto> rotation) {
        return required(rotation, "rotation").stream().map(shift -> Optional.ofNullable(shift).map(ShiftDto::toShift)).toList();
    }

    private static List<ShiftDto> shiftsOf(List<Optional<Shift>> rotation) {
        return rotation.stream().map(s -> s.map(ShiftDto::from).orElse(null)).toList();
    }
}
