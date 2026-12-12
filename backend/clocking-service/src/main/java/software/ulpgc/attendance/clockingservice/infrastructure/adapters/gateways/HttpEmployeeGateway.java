package software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways;

import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(String url) {
        this.client = new ServiceClient(url, "Employee");
    }

    @Override
    public boolean exists(String code) {
        return client.get("employees", code).isPresent();
    }
}
