package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import software.ulpgc.attendance.schedule.architecture.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public record ScheduleDto(String id, String type, String name, List<String> days, TimeSlotDto slot, TimeSlotDto morning,
                          TimeSlotDto afternoon, String start, List<ShiftDto> rotation, CycleDto cycle) {
    public static ScheduleDto from(String id, Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule s -> new ScheduleDto(id, "continuous", s.name(), namesOf(s.days()), TimeSlotDto.from(s.slot()), null, null, null, null, null);
            case SplitSchedule s -> new ScheduleDto(id, "split", s.name(), namesOf(s.days()), null, TimeSlotDto.from(s.morning()), TimeSlotDto.from(s.afternoon()), null, null, null);
            case RotatingSchedule s -> new ScheduleDto(id, "rotating", s.name(), null, null, null, null, s.start().toString(), shiftsOf(s.rotation()), null);
            case OnCallSchedule s -> new ScheduleDto(id, "on-call", s.name(), null, TimeSlotDto.from(s.slot()), null, null, null, null, CycleDto.from(s.cycle()));
        };
    }

    public Schedule toSchedule() {
        return switch (Objects.requireNonNull(type, "Missing type")) {
            case "continuous" -> new ContinuousSchedule(name, daysOf(days), slot.toTimeSlot());
            case "split" -> new SplitSchedule(name, daysOf(days), morning.toTimeSlot(), afternoon.toTimeSlot());
            case "rotating" -> new RotatingSchedule(name, LocalDate.parse(start), rotation.stream().map(s -> Optional.ofNullable(s).map(ShiftDto::toShift)).toList());
            case "on-call" -> new OnCallSchedule(name, cycle.toCycle(), slot.toTimeSlot());
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

    private static List<String> namesOf(Set<DayOfWeek> days) {
        return days.stream().sorted().map(DayOfWeek::name).toList();
    }

    private static Set<DayOfWeek> daysOf(List<String> days) {
        return days.stream().map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }

    private static List<ShiftDto> shiftsOf(List<Optional<Shift>> rotation) {
        return rotation.stream().map(s -> s.map(ShiftDto::from).orElse(null)).toList();
    }
}
