package software.ulpgc.attendance.assignmentservice.architecture.usecases;



public class DepartmentNotFoundException extends RuntimeException {
    public DepartmentNotFoundException(String name) {
        super("Department not found: " + name);
    }
}
