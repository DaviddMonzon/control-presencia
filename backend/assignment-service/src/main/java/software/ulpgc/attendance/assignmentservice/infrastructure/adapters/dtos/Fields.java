package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Fields {
    public static <T> T required(T value, String name) {
        if (value == null) throw new IllegalArgumentException("Missing " + name);
        return value;
    }

    public static LocalDate date(String value, String name) {
        try {
            return LocalDate.parse(required(value, name));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid " + name + ": " + value);
        }
    }
}
