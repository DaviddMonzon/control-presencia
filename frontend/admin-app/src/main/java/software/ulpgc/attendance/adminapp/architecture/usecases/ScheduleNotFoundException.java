package software.ulpgc.attendance.adminapp.architecture.usecases;

public class ScheduleNotFoundException extends RuntimeException {
    public ScheduleNotFoundException(String id) {
        super(id);
    }
}
