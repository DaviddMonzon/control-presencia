package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class Form {
    private final Map<String, List<String>> values;

    public Form(Map<String, List<String>> values) {
        this.values = values;
    }

    public String get(String name) {
        return at(name, 0);
    }

    public String at(String name, int index) {
        List<String> found = all(name);
        return index < found.size() ? found.get(index).strip() : "";
    }

    public List<String> all(String name) {
        return values.getOrDefault(name, List.of());
    }

    public static Optional<LocalDate> date(String text) {
        return parsed(text, LocalDate::parse);
    }

    public static Optional<LocalTime> time(String text) {
        return parsed(text, LocalTime::parse);
    }

    private static <T> Optional<T> parsed(String text, Function<String, T> parser) {
        try {
            return Optional.of(parser.apply(text));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
