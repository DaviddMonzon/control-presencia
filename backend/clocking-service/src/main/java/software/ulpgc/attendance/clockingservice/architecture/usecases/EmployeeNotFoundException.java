package software.ulpgc.attendance.clockingservice.architecture.usecases;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String code) {
        super("Employee not found: " + code);
    }
}
