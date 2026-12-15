package software.ulpgc.attendance.presenceservice.architecture.usecases;

public class AssignedScheduleNotFoundException extends RuntimeException {
    public AssignedScheduleNotFoundException(String id) {
        super("Assigned schedule not found: " + id);
    }
}
