package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

public class InvalidTerminalKeyException extends RuntimeException {
    public InvalidTerminalKeyException() {
        super("Missing or invalid terminal key");
    }
}
