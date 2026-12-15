package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

public record Cycle(LocalDate start, int length) {
    public Cycle {
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (length <= 0) throw new IllegalArgumentException("Invalid length: " + length);
    }

    public int dayOf(LocalDate date) {
        return Math.floorMod(DAYS.between(start, date), length);
    }

    public boolean startsOn(LocalDate date) {
        return dayOf(date) == 0;
    }
}
