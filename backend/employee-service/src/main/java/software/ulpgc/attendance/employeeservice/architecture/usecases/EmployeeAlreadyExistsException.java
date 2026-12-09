package software.ulpgc.attendance.employeeservice.architecture.usecases;

public class EmployeeAlreadyExistsException extends RuntimeException {
    public EmployeeAlreadyExistsException(String code) {
        super("Employee already exists: " + code);
    }
}
