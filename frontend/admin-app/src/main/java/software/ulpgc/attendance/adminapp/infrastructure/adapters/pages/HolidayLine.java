package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Holiday;

public record HolidayLine(String date, String name) {
    public static HolidayLine of(Holiday holiday) {
        return new HolidayLine(SpanishText.date(holiday.date()), holiday.name());
    }
}
