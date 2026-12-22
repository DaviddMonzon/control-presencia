package software.ulpgc.attendance.clockingapp.architecture.usecases;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String code) {
        super(code);
    }
}
