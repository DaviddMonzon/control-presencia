package software.ulpgc.attendance.scheduleservice.architecture.model;

public record Shift(String name, TimeSlot slot) {
    public Shift {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
        if (slot == null) throw new IllegalArgumentException("Missing slot");
    }
}
