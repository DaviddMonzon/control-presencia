package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;



public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
