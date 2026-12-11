package software.ulpgc.attendance.assignmentservice.architecture.usecases;

public class ScheduleNotFoundException extends RuntimeException {
    public ScheduleNotFoundException(String id) {
        super("Schedule not found: " + id);
    }
}
