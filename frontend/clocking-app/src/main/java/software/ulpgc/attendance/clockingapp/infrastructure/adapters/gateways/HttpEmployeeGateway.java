package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public Optional<Employee> find(String code) {
        return client.get(path("v1", "employees", code), Map.of())
                .map(json -> client.read(json, body -> new Gson().fromJson(body, EmployeeJson.class).toEmployee()));
    }

    private record EmployeeJson(String code, String firstName, String lastName, String department, String hiredOn, String leftOn) {
        Employee toEmployee() {
            return new Employee(code, firstName + " " + lastName, department, LocalDate.parse(hiredOn), Optional.ofNullable(leftOn).map(LocalDate::parse));
        }
    }
}
