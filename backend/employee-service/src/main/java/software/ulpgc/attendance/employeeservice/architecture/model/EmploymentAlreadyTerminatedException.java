package software.ulpgc.attendance.employeeservice.architecture.model;

public class EmploymentAlreadyTerminatedException extends RuntimeException {
    public EmploymentAlreadyTerminatedException(String code) {
        super("Employment already terminated: " + code);
    }
}
