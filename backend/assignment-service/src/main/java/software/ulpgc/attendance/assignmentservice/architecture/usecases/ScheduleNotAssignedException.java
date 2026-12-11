package software.ulpgc.attendance.assignmentservice.architecture.usecases;

public class ScheduleNotAssignedException extends RuntimeException {
    public ScheduleNotAssignedException(String code) {
        super("No schedule assigned to employee: " + code);
    }
}
