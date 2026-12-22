package software.ulpgc.attendance.reportapp.architecture.usecases;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String code) {
        super(code);
    }
}
