package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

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

    public static <E extends Enum<E>> E oneOf(Class<E> type, String value, String name) {
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> constant.name().equalsIgnoreCase(required(value, name).strip()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid " + name + ": " + value));
    }
}
