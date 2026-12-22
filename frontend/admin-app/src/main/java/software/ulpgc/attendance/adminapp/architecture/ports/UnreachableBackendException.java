package software.ulpgc.attendance.adminapp.architecture.ports;

public class UnreachableBackendException extends BackendException {
    public UnreachableBackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
