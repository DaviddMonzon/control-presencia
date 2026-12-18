package software.ulpgc.attendance.presenceservice.architecture.usecases;

public class AlertNotFoundException extends RuntimeException {
    public AlertNotFoundException(String id) {
        super("Alert not found: " + id);
    }
}
