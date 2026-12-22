package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import java.time.LocalDateTime;

public record HomePage(String day, String time, String code, String error, String failure, boolean retries) {
    public static HomePage at(LocalDateTime now) {
        return new HomePage(SpanishTime.day(now), SpanishTime.time(now), "", "", "", false);
    }

    public HomePage withError(String rejectedCode, String message) {
        return new HomePage(day, time, rejectedCode, message, failure, retries);
    }

    public HomePage withFailure(String message) {
        return new HomePage(day, time, code, error, message, true);
    }
}
