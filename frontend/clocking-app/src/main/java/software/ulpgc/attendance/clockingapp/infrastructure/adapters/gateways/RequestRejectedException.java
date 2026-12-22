package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

public class RequestRejectedException extends RuntimeException {
    public RequestRejectedException(String error) {
        super(error);
    }

    public boolean isAbout(String prefix) {
        return getMessage().startsWith(prefix);
    }
}
