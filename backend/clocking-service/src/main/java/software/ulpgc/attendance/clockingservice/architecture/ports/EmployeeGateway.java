package software.ulpgc.attendance.clockingservice.architecture.ports;

public interface EmployeeGateway {
    boolean exists(String code);
}
