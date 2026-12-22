package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

public record Period(LocalDate from, LocalDate to) {
    private static final int MAX_DAYS = 31;

    public String error() {
        if (to.isBefore(from)) return "La fecha final es anterior a la inicial.";
        return DAYS.between(from, to) >= MAX_DAYS ? "Como máximo " + MAX_DAYS + " días." : "";
    }
}
