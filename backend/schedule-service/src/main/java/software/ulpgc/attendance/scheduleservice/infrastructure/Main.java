package software.ulpgc.attendance.scheduleservice.infrastructure;

import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.*;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.PostgresScheduleStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Optional;

public class Main {
    static void main() throws SQLException {
        ScheduleStore store = new PostgresScheduleStore(dataSource());
        if (Boolean.parseBoolean(env("SAMPLE_DATA", "false"))) new SampleSchedules().addTo(store);
        Javalin.create(config -> init(config, store)).start(Integer.parseInt(env("SCHEDULE_PORT", "8081")));
    }

    private static DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(env("SCHEDULE_DB_URL", "jdbc:postgresql://localhost:5432/schedules"));
        dataSource.setUsername(env("SCHEDULE_DB_USER", "schedule"));
        dataSource.setPassword(env("SCHEDULE_DB_PASSWORD", "schedule"));
        return dataSource;
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, ScheduleStore store) {
        config.routes.post("/v1/schedules", new CreateScheduleEndPoint(new CreateScheduleUseCase(store)));
        config.routes.get("/v1/schedules", new RetrieveAllSchedulesEndPoint(new RetrieveAllSchedulesUseCase(store)));
        config.routes.get("/v1/schedules/{id}", new RetrieveScheduleEndPoint(new RetrieveScheduleUseCase(store)));
        config.routes.get("/v1/schedules/{id}/periods", new RetrieveScheduledPeriodsEndPoint(new RetrieveScheduledPeriodsUseCase(store)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorResponses.registerIn(config);
    }
}
