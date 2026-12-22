package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.adminapp.architecture.model.Shift;

import java.util.List;
import java.util.Optional;

record ShiftJson(String name, SlotJson slot) {
    static List<ShiftJson> of(List<Optional<Shift>> rotation) {
        return rotation.stream().map(shift -> shift.map(found -> new ShiftJson(found.name(), SlotJson.of(found.slot()))).orElse(null)).toList();
    }

    static List<Optional<Shift>> toRotation(List<ShiftJson> rotation) {
        return rotation.stream().map(shift -> Optional.ofNullable(shift).map(found -> new Shift(found.name(), found.slot().toSlot()))).toList();
    }
}
