package software.ulpgc.attendance.schedule.architecture.usecases;

public class ScheduleNotFoundException extends RuntimeException {
    public ScheduleNotFoundException(String id) {
        super("Schedule not found: " + id);
    }
}
