package software.ulpgc.attendance.clockingapp.architecture.ports;

public class UnreachableBackendException extends BackendException {
    public UnreachableBackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
