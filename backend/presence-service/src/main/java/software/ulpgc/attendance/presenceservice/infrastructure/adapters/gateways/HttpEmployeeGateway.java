package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.presenceservice.architecture.model.Employment;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Employee");
    }

    @Override
    public Optional<Employment> employmentOf(String code) {
        return client.get(path("employees", code)).map(json -> client.read(json, body -> new Gson().fromJson(body, EmployeeJson.class).toEmployment()));
    }

    @Override
    public List<String> codes() {
        return client.get(path("employees")).map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, EmployeeJson[].class))
                .map(employee -> Objects.requireNonNull(employee.code())).toList())).orElse(List.of());
    }

    private record EmployeeJson(String code, String hiredOn, String leftOn) {
        Employment toEmployment() {
            return new Employment(LocalDate.parse(hiredOn), Optional.ofNullable(leftOn).map(LocalDate::parse));
        }
    }
}
