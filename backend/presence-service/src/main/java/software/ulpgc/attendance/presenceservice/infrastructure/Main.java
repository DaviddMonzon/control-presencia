package software.ulpgc.attendance.presenceservice.infrastructure;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.presenceservice.architecture.usecases.*;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.InvalidResponseException;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpAssignmentGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpClockingGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpScheduleGateway;

import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.lang.System.Logger.Level.ERROR;

public class Main {
    private static final System.Logger LOGGER = System.getLogger(Main.class.getName());

    static void main() {
        HttpEmployeeGateway employees = new HttpEmployeeGateway(env("EMPLOYEE_SERVICE_URL", "http://localhost:8080"));
        RetrievePresenceUseCase presence = new RetrievePresenceUseCase(employees,
                new HttpAssignmentGateway(env("ASSIGNMENT_SERVICE_URL", "http://localhost:8082")),
                new HttpScheduleGateway(env("SCHEDULE_SERVICE_URL", "http://localhost:8081")),
                new HttpClockingGateway(env("CLOCKING_SERVICE_URL", "http://localhost:8083")),
                Duration.parse(env("PRESENCE_TOLERANCE", "PT5M")), Clock.systemDefaultZone());
        Javalin.create(config -> init(config, employees, presence)).start(Integer.parseInt(env("PRESENCE_PORT", "8084")));
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeGateway employees, RetrievePresenceUseCase presence) {
        RetrievePresenceReportUseCase report = new RetrievePresenceReportUseCase(presence, Clock.systemDefaultZone());
        config.routes.get("/v1/employees/{code}/presence", new RetrievePresenceEndPoint(presence));
        config.routes.get("/v1/employees/{code}/report", new RetrievePresenceReportEndPoint(report));
        config.routes.get("/v1/presence", new RetrieveAllPresencesEndPoint(new RetrieveAllPresencesUseCase(employees, presence)));
        config.routes.get("/v1/incidents", new RetrieveIncidentsEndPoint(new RetrieveIncidentsUseCase(employees, report)));
        config.routes.exception(Exception.class, Main::unexpected);
        config.routes.exception(IllegalArgumentException.class,
                (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(FutureDateException.class,
                (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(EmployeeNotFoundException.class,
                (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(ScheduleNotAssignedException.class,
                (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(InactiveEmployeeException.class,
                (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(AssignedScheduleNotFoundException.class,
                (exception, context) -> error(context, 502, exception.getMessage()));
        config.routes.exception(InvalidResponseException.class,
                (exception, context) -> error(context, 502, exception.getMessage()));
        config.routes.exception(UncheckedIOException.class,
                (exception, context) -> error(context, 503, exception.getMessage()));
    }

    private static void unexpected(Exception exception, Context context) {
        LOGGER.log(ERROR, "Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
