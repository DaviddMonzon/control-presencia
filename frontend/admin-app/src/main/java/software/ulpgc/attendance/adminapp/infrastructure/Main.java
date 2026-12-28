package software.ulpgc.attendance.adminapp.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateEmployeeUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateHolidayUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateScheduleUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveCurrentSchedulesUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveSchedulesInUseUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.TerminateEmploymentUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.AssignmentsEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.CreateEmployeeEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.CreateScheduleEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.EmployeesEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.EmployeesView;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.NewScheduleEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.ScheduleEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.SchedulesEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.Site;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.TerminateEmploymentEndPoint;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.HttpAssignmentGateway;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.HttpScheduleGateway;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways.ServiceClient;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

public class Main {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    static void main() {
        Javalin.create(config -> init(config, new HttpEmployeeGateway(clientOf("EMPLOYEE_SERVICE_URL", "http://localhost:8080")),
                        new HttpScheduleGateway(clientOf("SCHEDULE_SERVICE_URL", "http://localhost:8081")),
                        new HttpAssignmentGateway(clientOf("ASSIGNMENT_SERVICE_URL", "http://localhost:8082")), Clock.systemDefaultZone()))
                .start(Integer.parseInt(env("ADMIN_APP_PORT", "8092")));
    }

    private static ServiceClient clientOf(String variable, String fallback) {
        return new ServiceClient(env(variable, fallback), TIMEOUT);
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank()).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeGateway employees, ScheduleGateway schedules, AssignmentGateway assignments, Clock clock) {
        Site site = new Site(clock);
        RetrieveSchedulesInUseUseCase inUse = new RetrieveSchedulesInUseUseCase(schedules, assignments);
        AssignmentsEndPoint assignmentsEndPoint = new AssignmentsEndPoint(new AssignScheduleUseCase(assignments), assignments, employees, schedules, site);
        ScheduleEndPoint scheduleEndPoint = new ScheduleEndPoint(inUse, new CreateHolidayUseCase(schedules), schedules, employees, site);
        EmployeesView view = new EmployeesView(employees, new RetrieveCurrentSchedulesUseCase(schedules, assignments), site);
        config.staticFiles.add("/public", Location.CLASSPATH);
        config.routes.get("/", context -> context.redirect("/schedules"));
        config.routes.get("/schedules", new SchedulesEndPoint(inUse, employees, site));
        config.routes.post("/schedules", new CreateScheduleEndPoint(new CreateScheduleUseCase(schedules), site));
        config.routes.get("/schedules/new", new NewScheduleEndPoint(site));
        config.routes.get("/schedules/{id}", scheduleEndPoint);
        config.routes.post("/schedules/{id}/holidays", scheduleEndPoint::createHoliday);
        config.routes.get("/assignments", assignmentsEndPoint);
        config.routes.post("/assignments", assignmentsEndPoint::create);
        config.routes.get("/employees", new EmployeesEndPoint(view, site));
        config.routes.post("/employees", new CreateEmployeeEndPoint(new CreateEmployeeUseCase(employees), employees, view));
        config.routes.post("/employees/{code}/termination", new TerminateEmploymentEndPoint(new TerminateEmploymentUseCase(employees), employees, view));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorPages.registerIn(config, site);
    }
}
