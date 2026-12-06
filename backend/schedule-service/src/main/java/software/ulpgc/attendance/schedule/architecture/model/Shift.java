package software.ulpgc.attendance.schedule.architecture.model;

public record Shift(String name, TimeSlot slot) {
    public Shift {
        if (name.isBlank()) throw new IllegalArgumentException("Missing name");
    }
}
