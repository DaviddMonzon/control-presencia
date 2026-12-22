package software.ulpgc.attendance.reportapp.architecture.ports;

public class BackendException extends RuntimeException {
    public BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
