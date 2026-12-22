package software.ulpgc.attendance.reportapp.architecture.ports;

public class UnreachableBackendException extends BackendException {
    public UnreachableBackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
