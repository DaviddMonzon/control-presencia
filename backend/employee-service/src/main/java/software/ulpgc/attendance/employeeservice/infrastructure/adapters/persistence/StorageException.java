package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;



public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
