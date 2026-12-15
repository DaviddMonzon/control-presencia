package software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways;

public class InvalidResponseException extends RuntimeException {
    public InvalidResponseException(String service, Throwable cause) {
        super(service + " service answered invalid data", cause);
    }
}
