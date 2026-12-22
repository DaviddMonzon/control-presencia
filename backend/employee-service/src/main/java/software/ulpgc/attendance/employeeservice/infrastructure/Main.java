package software.ulpgc.attendance.employeeservice.infrastructure;

import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;
import software.ulpgc.attendance.employeeservice.architecture.usecases.*;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.PostgresEmployeeStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Optional;

public class Main {
    static void main() throws SQLException {
        EmployeeStore store = new PostgresEmployeeStore(dataSource());
        if (Boolean.parseBoolean(env("SAMPLE_DATA", "false"))) new SampleEmployees().addTo(store);
        Javalin.create(config -> init(config, store)).start(Integer.parseInt(env("EMPLOYEE_PORT", "8080")));
    }

    private static DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(env("EMPLOYEE_DB_URL", "jdbc:postgresql://localhost:5432/employees"));
        dataSource.setUsername(env("EMPLOYEE_DB_USER", "employee"));
        dataSource.setPassword(env("EMPLOYEE_DB_PASSWORD", "employee"));
        return dataSource;
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeStore store) {
        config.routes.post("/v1/employees", new CreateEmployeeEndPoint(new CreateEmployeeUseCase(store)));
        config.routes.get("/v1/employees", new RetrieveAllEmployeesEndPoint(new RetrieveAllEmployeesUseCase(store)));
        config.routes.get("/v1/employees/{code}", new RetrieveEmployeeEndPoint(new RetrieveEmployeeUseCase(store)));
        config.routes.post("/v1/employees/{code}/termination", new TerminateEmploymentEndPoint(new TerminateEmploymentUseCase(store)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorResponses.registerIn(config);
    }
}
