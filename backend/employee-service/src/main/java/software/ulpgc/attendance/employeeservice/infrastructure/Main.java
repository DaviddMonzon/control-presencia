package software.ulpgc.attendance.employeeservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.attendance.employeeservice.architecture.model.EmploymentAlreadyTerminatedException;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;
import software.ulpgc.attendance.employeeservice.architecture.usecases.*;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.PostgresEmployeeStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.lang.System.Logger.Level.ERROR;

public class Main {
    private static final System.Logger LOGGER = System.getLogger(Main.class.getName());

    static void main() throws SQLException {
        EmployeeStore store = new PostgresEmployeeStore(dataSource());
        new SampleEmployees().addTo(store);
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
        config.routes.exception(Exception.class, Main::unexpected);
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(EmployeeNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EmployeeAlreadyExistsException.class,
                (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(EmploymentAlreadyTerminatedException.class,
                (exception, context) -> error(context, 409, exception.getMessage()));
    }

    private static void unexpected(Exception exception, Context context) {
        LOGGER.log(ERROR, "Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
