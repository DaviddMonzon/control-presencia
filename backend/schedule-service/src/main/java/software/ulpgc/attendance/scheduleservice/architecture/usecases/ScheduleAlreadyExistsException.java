package software.ulpgc.attendance.scheduleservice.architecture.usecases;

public class ScheduleAlreadyExistsException extends RuntimeException {
    public ScheduleAlreadyExistsException(String name) {
        super("Schedule already exists: " + name);
    }
}
