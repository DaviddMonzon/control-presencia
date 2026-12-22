package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.ServiceClient.path;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public List<Employee> all() {
        return client.get("/v1/employees", Map.of())
                .map(json -> client.read(json, body -> Arrays.stream(new Gson().fromJson(body, EmployeeJson[].class)).map(EmployeeJson::toEmployee).toList()))
                .orElse(List.of());
    }

    @Override
    public void create(Employee employee) {
        Refusals.translate(() -> client.post("/v1/employees", new Gson().toJson(EmployeeJson.of(employee)), Map.of()));
    }

    @Override
    public void terminate(String code, LocalDate lastDay) {
        Refusals.translate(() -> client.post(path("v1", "employees", code, "termination"), new Gson().toJson(Map.of("date", lastDay.toString())), Map.of()));
    }

    private record EmployeeJson(String code, String firstName, String lastName, String department, String hiredOn, String leftOn) {
        static EmployeeJson of(Employee employee) {
            return new EmployeeJson(employee.code(), employee.firstName(), employee.lastName(), employee.department(), employee.hiredOn().toString(),
                    employee.leftOn().map(LocalDate::toString).orElse(null));
        }

        Employee toEmployee() {
            return new Employee(code, firstName, lastName, department, LocalDate.parse(hiredOn), Optional.ofNullable(leftOn).map(LocalDate::parse));
        }
    }
}
