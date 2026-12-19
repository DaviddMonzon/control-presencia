package software.ulpgc.attendance.employeeservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import software.ulpgc.attendance.employeeservice.architecture.model.EmploymentAlreadyTerminatedException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeAlreadyExistsException;
import software.ulpgc.attendance.employeeservice.architecture.usecases.EmployeeNotFoundException;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.StorageException;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.lang.System.Logger.Level.ERROR;

public class ErrorResponses {
    private static final System.Logger LOGGER = System.getLogger(ErrorResponses.class.getName());

    public static void registerIn(JavalinConfig config) {
        config.routes.exception(Exception.class, ErrorResponses::unexpected);
        config.routes.exception(HttpResponseException.class, (exception, context) -> error(context, exception.getStatus(), exception.getMessage()));
        map(config, IllegalArgumentException.class, 400);
        map(config, JsonParseException.class, 400, "Invalid JSON");
        map(config, EmployeeNotFoundException.class, 404);
        map(config, EmployeeAlreadyExistsException.class, 409);
        map(config, EmploymentAlreadyTerminatedException.class, 409);
        map(config, StorageException.class, 503);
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
