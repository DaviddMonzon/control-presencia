package software.ulpgc.attendance.clockingapp.architecture.usecases;

public class ClockingAlreadyRegisteredException extends RuntimeException {
    public ClockingAlreadyRegisteredException(String code) {
        super(code);
    }
}
