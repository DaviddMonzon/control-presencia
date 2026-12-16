package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.util.Optional;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Employee");
    }

    @Override
    public Optional<String> departmentOf(String code) {
        return client.get("employees", code)
                .map(json -> client.read(json, body -> new Gson().fromJson(body, EmployeeJson.class).department()));
    }

    private record EmployeeJson(String department) {
    }
}
