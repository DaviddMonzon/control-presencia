package software.ulpgc.attendance.clockingapp.architecture.usecases;

public class ClockingNotAllowedException extends RuntimeException {
    public ClockingNotAllowedException(String code) {
        super(code);
    }
}
