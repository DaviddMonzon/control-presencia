package software.ulpgc.attendance.assignmentservice.infrastructure;

import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.assignmentservice.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.*;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways.HttpScheduleGateway;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.PostgresAssignmentStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Optional;

public class Main {
    static void main() throws SQLException {
        AssignmentStore store = new PostgresAssignmentStore(dataSource());
        EmployeeGateway employees = new HttpEmployeeGateway(env("EMPLOYEE_SERVICE_URL", "http://localhost:8080"));
        ScheduleGateway schedules = new HttpScheduleGateway(env("SCHEDULE_SERVICE_URL", "http://localhost:8081"));
        Javalin.create(config -> init(config, store, employees, schedules)).start(Integer.parseInt(env("ASSIGNMENT_PORT", "8082")));
    }

    private static DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(env("ASSIGNMENT_DB_URL", "jdbc:postgresql://localhost:5432/assignments"));
        dataSource.setUsername(env("ASSIGNMENT_DB_USER", "assignment"));
        dataSource.setPassword(env("ASSIGNMENT_DB_PASSWORD", "assignment"));
        return dataSource;
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, AssignmentStore store, EmployeeGateway employees, ScheduleGateway schedules) {
        RetrieveAssignmentHistoryUseCase history = new RetrieveAssignmentHistoryUseCase(store, employees);
        config.routes.post("/v1/assignments", new AssignScheduleEndPoint(new AssignScheduleUseCase(store, employees, schedules)));
        config.routes.get("/v1/assignments", new RetrieveAllAssignmentsEndPoint(new RetrieveAllAssignmentsUseCase(store)));
        config.routes.get("/v1/assignments/{id}", new RetrieveAssignmentEndPoint(new RetrieveAssignmentUseCase(store)));
        config.routes.get("/v1/employees/{code}/assignments", new RetrieveEmployeeAssignmentsEndPoint(history));
        config.routes.get("/v1/departments/{name}/assignments", new RetrieveDepartmentAssignmentsEndPoint(history));
        config.routes.get("/v1/employees/{code}/assignments/applicable",
                new RetrieveApplicableAssignmentEndPoint(new RetrieveApplicableAssignmentUseCase(store, employees)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorResponses.registerIn(config);
    }
}
