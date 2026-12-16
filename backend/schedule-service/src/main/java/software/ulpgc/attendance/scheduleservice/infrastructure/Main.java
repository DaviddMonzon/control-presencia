package software.ulpgc.attendance.scheduleservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.*;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.PostgresScheduleStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.lang.System.Logger.Level.ERROR;

public class Main {
    private static final System.Logger LOGGER = System.getLogger(Main.class.getName());

    static void main() throws SQLException {
        ScheduleStore store = new PostgresScheduleStore(dataSource());
        new SampleSchedules().addTo(store);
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
        config.routes.exception(Exception.class, Main::unexpected);
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(DateTimeException.class, (exception, context) -> error(context, 400, "Invalid date or time"));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(ScheduleNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
    }

    private static void unexpected(Exception exception, Context context) {
        LOGGER.log(ERROR, "Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
