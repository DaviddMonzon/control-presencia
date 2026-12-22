package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public record NewSchedulePage(ScheduleForm form, List<TypeChoice> types, List<Choice> week, boolean weekly, boolean split, boolean rotating, boolean onCall, Map<String, String> errors) {
    public static NewSchedulePage of(ScheduleForm form, Map<String, String> errors) {
        return new NewSchedulePage(form, TypeChoice.of(form.type()), weekOf(form.days()), form.type() == ScheduleType.CONTINUOUS || form.type() == ScheduleType.SPLIT,
                form.type() == ScheduleType.SPLIT, form.type() == ScheduleType.ROTATING, form.type() == ScheduleType.ON_CALL, errors);
    }

    private static List<Choice> weekOf(List<String> days) {
        return Arrays.stream(DayOfWeek.values()).map(day -> new Choice(day.name(), SpanishText.capitalized(SpanishText.date(day, "EEE")), days.contains(day.name()))).toList();
    }
}
