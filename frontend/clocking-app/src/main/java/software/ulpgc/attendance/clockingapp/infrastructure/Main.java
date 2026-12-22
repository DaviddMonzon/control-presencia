package software.ulpgc.attendance.clockingapp.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ActiveEmployees;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RegisterClockingUseCase;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RetrieveLastClockingUseCase;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RetrieveWorkdayUseCase;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints.ConfirmationEndPoint;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints.Kiosk;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints.RegisterClockingEndPoint;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints.WorkdayEndPoint;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.HttpClockingGateway;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.HttpPresenceGateway;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.HttpScheduleGateway;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways.ServiceClient;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

public class Main {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    static void main() {
        ServiceClient schedules = clientOf("SCHEDULE_SERVICE_URL", "http://localhost:8081");
        ServiceClient assignments = clientOf("ASSIGNMENT_SERVICE_URL", "http://localhost:8082");
        ServiceClient clockings = clientOf("CLOCKING_SERVICE_URL", "http://localhost:8083");
        Javalin.create(config -> init(config, new HttpEmployeeGateway(clientOf("EMPLOYEE_SERVICE_URL", "http://localhost:8080")),
                        new HttpClockingGateway(clockings, env("TERMINAL_KEY", "local-terminal-key")),
                        new HttpPresenceGateway(clientOf("PRESENCE_SERVICE_URL", "http://localhost:8084")),
                        new HttpScheduleGateway(assignments, schedules), Clock.systemDefaultZone()))
                .start(Integer.parseInt(env("CLOCKING_APP_PORT", "8090")));
    }

    private static ServiceClient clientOf(String variable, String fallback) {
        return new ServiceClient(env(variable, fallback), TIMEOUT);
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank()).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeGateway employees, ClockingGateway clockings, PresenceGateway presence,
                     ScheduleGateway schedules, Clock clock) {
        ActiveEmployees active = new ActiveEmployees(employees);
        RetrieveWorkdayUseCase workdays = new RetrieveWorkdayUseCase(active, clockings, presence, schedules, clock);
        Kiosk kiosk = new Kiosk(clock);
        config.staticFiles.add("/public", Location.CLASSPATH);
        config.routes.get("/", kiosk::showHome);
        config.routes.get("/workday", new WorkdayEndPoint(workdays, kiosk));
        config.routes.post("/clockings", new RegisterClockingEndPoint(new RegisterClockingUseCase(active, clockings, clock), workdays, kiosk));
        config.routes.get("/confirmation", new ConfirmationEndPoint(new RetrieveLastClockingUseCase(active, clockings, presence, clock), kiosk));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorPages.registerIn(config, kiosk);
    }
}
