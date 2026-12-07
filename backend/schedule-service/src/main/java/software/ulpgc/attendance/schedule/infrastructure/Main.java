package software.ulpgc.attendance.schedule.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.schedule.architecture.usecases.*;
import software.ulpgc.attendance.schedule.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.SqliteScheduleStore;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        String database = Optional.ofNullable(System.getenv("SCHEDULE_DB")).orElse("schedules.db");
        ScheduleStore store = new SqliteScheduleStore(DriverManager.getConnection("jdbc:sqlite:" + database));
        new SampleSchedules().addTo(store);
        Javalin.create(config -> init(config, store)).start(8081);
    }

    private static void init(JavalinConfig config, ScheduleStore store) {
        config.routes.post("/schedules", new CreateScheduleEndPoint(new CreateScheduleUseCase(store)));
        config.routes.get("/schedules", new RetrieveAllSchedulesEndPoint(new RetrieveAllSchedulesUseCase(store)));
        config.routes.get("/schedules/{id}", new RetrieveScheduleEndPoint(new RetrieveScheduleUseCase(store)));
        config.routes.get("/schedules/{id}/periods", new RetrieveScheduledPeriodsEndPoint(new RetrieveScheduledPeriodsUseCase(store)));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(DateTimeException.class, (exception, context) -> error(context, 400, "Invalid date or time"));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(NullPointerException.class, (exception, context) -> error(context, 400, "Missing field"));
        config.routes.exception(ScheduleNotFoundException.class, (exception, context) -> error(context, 404, "Schedule not found"));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
