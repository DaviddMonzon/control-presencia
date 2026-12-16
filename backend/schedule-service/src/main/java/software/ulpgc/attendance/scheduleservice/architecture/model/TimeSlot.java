package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, Duration length) {
    private static final Duration MAX_LENGTH = Duration.ofHours(24);

    public TimeSlot {
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (length == null) throw new IllegalArgumentException("Missing length");
        if (!length.isPositive()) throw new IllegalArgumentException("Invalid length: " + length);
        if (length.compareTo(MAX_LENGTH) > 0) throw new IllegalArgumentException("Length over 24 hours: " + length);
    }

    public static LengthStep<TimeSlot> at(int hour, int minute) {
        return new SlotStep<TimeSlot>(slot -> slot).at(hour, minute);
    }

    public ScheduledPeriod on(LocalDate date, String label) {
        return new ScheduledPeriod(label, date.atTime(start), date.atTime(start).plus(length));
    }
}
