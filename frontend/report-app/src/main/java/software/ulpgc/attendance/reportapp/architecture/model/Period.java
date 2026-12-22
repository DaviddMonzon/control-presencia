package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

public record Period(LocalDate from, LocalDate to) {
    public static final int MAX_DAYS = 31;

    public boolean isReversed() {
        return to.isBefore(from);
    }

    public boolean isTooLong() {
        return DAYS.between(from, to) >= MAX_DAYS;
    }

    public boolean endsAfter(LocalDate date) {
        return to.isAfter(date);
    }
}
