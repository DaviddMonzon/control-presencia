package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;

public record Choice(String value, String label, boolean selected) {
    public static List<Choice> of(List<String> values, String selected) {
        return values.stream().map(value -> new Choice(value, value, value.equals(selected))).toList();
    }
}
