package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.util.Arrays;
import java.util.List;

public record TypeChoice(String value, String label, String description, boolean selected) {
    public static List<TypeChoice> of(ScheduleType selected) {
        return Arrays.stream(ScheduleType.values()).map(type -> new TypeChoice(type.name(), type.label(), type.description(), type == selected)).toList();
    }
}
