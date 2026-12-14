package software.ulpgc.attendance.presenceservice.architecture.usecases;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String code) {
        super("Employee not found: " + code);
    }
}
