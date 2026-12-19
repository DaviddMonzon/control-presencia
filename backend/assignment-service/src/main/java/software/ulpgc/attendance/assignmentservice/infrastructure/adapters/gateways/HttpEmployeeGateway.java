package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

public class HttpEmployeeGateway implements EmployeeGateway {
    private final ServiceClient client;

    public HttpEmployeeGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Employee");
    }

    @Override
    public Optional<Employment> employmentOf(String code) {
        return client.get("employees", code)
                .map(json -> client.read(json, body -> new Gson().fromJson(body, EmploymentJson.class).toEmployment()));
    }

    @Override
    public Optional<Department> departmentNamed(String name) {
        return client.read(client.all("employees"), body -> Arrays.stream(new Gson().fromJson(body, EmploymentJson[].class))
                .map(EmploymentJson::department).filter(name.strip()::equalsIgnoreCase).findFirst().map(Department::new));
    }

    private record EmploymentJson(String code, String department, String hiredOn, String leftOn) {
        Employment toEmployment() {
            return new Employment(code, department, LocalDate.parse(hiredOn), Optional.ofNullable(leftOn).map(LocalDate::parse));
        }
    }
}
