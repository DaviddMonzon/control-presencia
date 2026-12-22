package software.ulpgc.attendance.adminapp.architecture.ports;

public class BackendException extends RuntimeException {
    public BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
