package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.io.IOException;
import java.util.Optional;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(String url) {
        this.client = new ServiceClient(url, "Employee");
    }

    @Override
    public Optional<String> departmentOf(String code) {
        return client.get("employees", code).map(this::departmentIn);
    }

    private String departmentIn(String json) {
        return Optional.ofNullable(new Gson().fromJson(json, JsonObject.class).get("department"))
                .map(JsonElement::getAsString)
                .orElseThrow(() -> client.unavailable(new IOException("Employee without department")));
    }
}
