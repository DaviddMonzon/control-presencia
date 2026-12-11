package software.ulpgc.attendance.clockingservice.architecture.usecases;

public class ClockingNotFoundException extends RuntimeException {
    public ClockingNotFoundException(String id) {
        super("Clocking not found: " + id);
    }
}
