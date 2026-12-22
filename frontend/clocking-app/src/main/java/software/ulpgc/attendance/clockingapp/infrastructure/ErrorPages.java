package software.ulpgc.attendance.clockingapp.infrastructure;

import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.attendance.clockingapp.architecture.ports.UnreachableBackendException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingNotAllowedException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.EmployeeNotFoundException;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints.Kiosk;

import static java.lang.System.Logger.Level.ERROR;

public class ErrorPages {
    private static final System.Logger LOGGER = System.getLogger(ErrorPages.class.getName());
    private static final String FAILURE = "No se ha podido completar. Inténtalo de nuevo en unos segundos.";

    public static void registerIn(JavalinConfig config, Kiosk kiosk) {
        config.routes.exception(Exception.class, (exception, context) -> failure(kiosk, context, exception, FAILURE));
        config.routes.exception(HttpResponseException.class, (exception, context) -> context.status(exception.getStatus()).result(""));
        config.routes.exception(NotFoundResponse.class, (_, context) -> context.status(302).header("Location", "/").result(""));
        config.routes.exception(UnreachableBackendException.class, (exception, context) -> failure(kiosk, context, exception, "Sin conexión con el servidor. Reintentando…"));
        config.routes.exception(EmployeeNotFoundException.class, (exception, context) ->
                kiosk.showError(context, 404, exception.getMessage(), "No hay nadie con el código " + exception.getMessage() + "."));
        config.routes.exception(ClockingNotAllowedException.class, (exception, context) ->
                kiosk.showError(context, 409, exception.getMessage(), "Este código no puede fichar. Habla con tu responsable."));
    }

    private static void failure(Kiosk kiosk, Context context, Exception exception, String message) {
        LOGGER.log(ERROR, "Request failed", exception);
        kiosk.showFailure(context, message);
    }
}
