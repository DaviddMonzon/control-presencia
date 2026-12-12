package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;

import java.util.List;
import java.util.Map;

import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.*;

public record ClockingDto(String id, String employee, String time, String type, String origin) {
    public static ClockingDto from(String id, Clocking clocking) {
        return new ClockingDto(id, clocking.employee(), clocking.time().toString(), clocking.type().name(),
                clocking.origin().name());
    }

    public static ClockingDto from(Map.Entry<String, Clocking> entry) {
        return from(entry.getKey(), entry.getValue());
    }

    public static List<ClockingDto> allFrom(Map<String, Clocking> clockings) {
        return clockings.entrySet().stream().map(ClockingDto::from).toList();
    }

    public Clocking toClocking() {
        return new Clocking(required(employee, "employee"), dateTime(time, "time"),
                oneOf(ClockingType.class, type, "type"), oneOf(ClockingOrigin.class, origin, "origin"));
    }
}
