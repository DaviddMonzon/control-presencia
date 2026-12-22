package software.ulpgc.attendance.clockingapp.architecture.ports;

public class BackendException extends RuntimeException {
    public BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
