package software.ulpgc.attendance.adminapp.architecture.model;

public record RegisteredSchedule(String id, Schedule schedule) {
    public String name() {
        return schedule.name();
    }
}
