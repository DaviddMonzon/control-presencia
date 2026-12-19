package software.ulpgc.attendance.presenceservice.infrastructure;

import com.google.gson.Gson;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import jakarta.jms.JMSRuntimeException;
import software.ulpgc.attendance.presenceservice.architecture.usecases.*;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.InvalidResponseException;

import java.io.UncheckedIOException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.lang.System.Logger.Level.ERROR;

public class ErrorResponses {
    private static final System.Logger LOGGER = System.getLogger(ErrorResponses.class.getName());

    public static void registerIn(JavalinConfig config) {
        config.routes.exception(Exception.class, ErrorResponses::unexpected);
        config.routes.exception(HttpResponseException.class, (exception, context) -> error(context, exception.getStatus(), exception.getMessage()));
        map(config, IllegalArgumentException.class, 400);
        map(config, FutureDateException.class, 400);
        map(config, EmployeeNotFoundException.class, 404);
        map(config, ScheduleNotAssignedException.class, 404);
        map(config, AlertNotFoundException.class, 404);
        map(config, InactiveEmployeeException.class, 409);
        map(config, AssignedScheduleNotFoundException.class, 502);
        map(config, InvalidResponseException.class, 502);
        map(config, UncheckedIOException.class, 503);
        map(config, JMSRuntimeException.class, 503, "Message broker unavailable");
    }

    private static <E extends Exception> void map(JavalinConfig config, Class<E> type, int status) {
        config.routes.exception(type, (exception, context) -> error(context, status, exception.getMessage()));
    }

    private static <E extends Exception> void map(JavalinConfig config, Class<E> type, int status, String message) {
        config.routes.exception(type, (exception, context) -> error(context, status, message));
    }

    private static void unexpected(Exception exception, Context context) {
        LOGGER.log(ERROR, "Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
