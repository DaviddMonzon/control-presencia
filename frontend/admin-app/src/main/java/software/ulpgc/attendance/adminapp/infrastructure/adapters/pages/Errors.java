package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.util.LinkedHashMap;
import java.util.Map;

public class Errors {
    private final Map<String, String> messages = new LinkedHashMap<>();

    public Errors check(boolean valid, String field, String message) {
        if (!valid) messages.putIfAbsent(field, message);
        return this;
    }

    public Errors checkDate(String text, String field, String missing) {
        return check(!text.isEmpty(), field, missing).check(Form.date(text).isPresent(), field, "Esa fecha no existe.");
    }

    public Map<String, String> all() {
        return Map.copyOf(messages);
    }
}
