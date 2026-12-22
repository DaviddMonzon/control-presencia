package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

public record SlotForm(String start, String length) {
    private static final int LONGEST = 24 * 60;

    public void check(Errors errors, String field) {
        errors.check(!start.isEmpty(), field, "Falta la hora de inicio.").check(Form.time(start).isPresent(), field, "Esa hora no existe.")
                .check(minutes() >= 1 && minutes() <= LONGEST, field, "La duración tiene que estar entre 1 minuto y 24 horas.");
    }

    public boolean isValid() {
        Errors errors = new Errors();
        check(errors, "slot");
        return errors.all().isEmpty();
    }

    public TimeSlot toSlot() {
        return new TimeSlot(LocalTime.parse(start), Duration.ofMinutes(minutes()));
    }

    private long minutes() {
        return length.matches("\\d{1,3}([.,]\\d{1,4})?") ? Math.round(Double.parseDouble(length.replace(',', '.')) * 60) : 0;
    }
}
