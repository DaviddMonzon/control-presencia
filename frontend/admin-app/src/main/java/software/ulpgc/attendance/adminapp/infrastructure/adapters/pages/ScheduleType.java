package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.util.Arrays;

public enum ScheduleType {
    CONTINUOUS("Continuo", "Un tramo, mismos días"), SPLIT("Partido", "Dos tramos al día"),
    ROTATING("Rotativo", "Turnos que rotan"), ON_CALL("Guardia", "Un día de cada N");

    private final String label;
    private final String description;

    ScheduleType(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }

    public static ScheduleType of(String name) {
        return Arrays.stream(values()).filter(type -> type.name().equals(name)).findFirst().orElse(CONTINUOUS);
    }
}
