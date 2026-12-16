package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;

import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.oneOf;
import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.required;

public record ClockingRequestDto(String employee, String type, String origin) {
    public String code() {
        return required(employee, "employee");
    }

    public ClockingType clockingType() {
        return oneOf(ClockingType.class, type, "type");
    }

    public ClockingOrigin clockingOrigin() {
        return oneOf(ClockingOrigin.class, origin, "origin");
    }
}
