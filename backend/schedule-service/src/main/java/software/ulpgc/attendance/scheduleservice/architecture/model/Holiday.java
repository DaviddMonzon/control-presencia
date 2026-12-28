package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;

public record Holiday(LocalDate date, String name) {
    public Holiday {
        if (date == null) throw new IllegalArgumentException("Missing date");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
    }
}
