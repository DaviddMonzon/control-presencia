package software.ulpgc.attendance.reportapp.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import software.ulpgc.attendance.reportapp.architecture.ports.AlertGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.reportapp.architecture.usecases.DismissAlertsUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveClockingsUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveDayUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveIncidentsUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveMonthlyClockingsUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveReportUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.VerifyChainsUseCase;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.DayEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.DismissAlertsEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.DownloadClockingsEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.IncidentsEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.RecordsEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.ReportEndPoint;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.Site;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.HttpAlertGateway;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.HttpClockingGateway;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.HttpPresenceGateway;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.HttpScheduleGateway;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways.ServiceClient;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

public class Main {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    static void main() {
        ServiceClient presence = new ServiceClient(env("PRESENCE_SERVICE_URL", "http://localhost:8084"), Duration.parse(env("REPORT_TIMEOUT", "PT3M")));
        Javalin.create(config -> init(config, new HttpEmployeeGateway(clientOf("EMPLOYEE_SERVICE_URL", "http://localhost:8080")),
                        new HttpPresenceGateway(presence), new HttpAlertGateway(clientOf("PRESENCE_SERVICE_URL", "http://localhost:8084")),
                        new HttpClockingGateway(clientOf("CLOCKING_SERVICE_URL", "http://localhost:8083")),
                        new HttpScheduleGateway(clientOf("ASSIGNMENT_SERVICE_URL", "http://localhost:8082"), clientOf("SCHEDULE_SERVICE_URL", "http://localhost:8081")),
                        Clock.systemDefaultZone()))
                .start(Integer.parseInt(env("REPORT_APP_PORT", "8091")));
    }

    private static ServiceClient clientOf(String variable, String fallback) {
        return new ServiceClient(env(variable, fallback), TIMEOUT);
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank()).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeGateway employees, PresenceGateway presence, AlertGateway alerts,
                     ClockingGateway clockings, ScheduleGateway schedules, Clock clock) {
        Site site = new Site(clock);
        config.staticFiles.add("/public", Location.CLASSPATH);
        config.routes.get("/", context -> context.redirect("/day"));
        config.routes.get("/day", new DayEndPoint(new RetrieveDayUseCase(employees, presence), employees, alerts, schedules, site));
        config.routes.post("/alerts/dismissal", new DismissAlertsEndPoint(new DismissAlertsUseCase(alerts)));
        config.routes.get("/report", new ReportEndPoint(new RetrieveReportUseCase(employees, presence), new RetrieveClockingsUseCase(clockings), employees, site));
        config.routes.get("/incidents", new IncidentsEndPoint(new RetrieveIncidentsUseCase(employees, presence), employees, site));
        config.routes.get("/records", new RecordsEndPoint(new VerifyChainsUseCase(clockings), employees, site));
        config.routes.get("/records/{code}/{month}.csv", new DownloadClockingsEndPoint(new RetrieveMonthlyClockingsUseCase(clockings)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorPages.registerIn(config, site);
    }
}
