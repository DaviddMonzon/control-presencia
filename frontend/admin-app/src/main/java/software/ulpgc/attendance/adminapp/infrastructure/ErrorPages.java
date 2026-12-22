package software.ulpgc.attendance.adminapp.infrastructure;

import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.attendance.adminapp.architecture.ports.UnreachableBackendException;
import software.ulpgc.attendance.adminapp.architecture.usecases.ScheduleNotFoundException;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints.Site;

import static java.lang.System.Logger.Level.ERROR;
import static java.lang.System.Logger.Level.WARNING;

public class ErrorPages {
    private static final System.Logger LOGGER = System.getLogger(ErrorPages.class.getName());

    public static void registerIn(JavalinConfig config, Site site) {
        config.routes.exception(Exception.class, (exception, context) -> failure(site, context, exception));
        config.routes.exception(HttpResponseException.class, (exception, context) -> context.status(exception.getStatus()).result(""));
        config.routes.exception(NotFoundResponse.class, (_, context) -> site.showMissing(context));
        config.routes.exception(ScheduleNotFoundException.class, (_, context) -> site.showFailure(context, 404, "Ese horario ya no existe. Recarga la lista.", false));
        config.routes.exception(UnreachableBackendException.class, (exception, context) -> {
            LOGGER.log(WARNING, exception.getMessage());
            site.showFailure(context, 503, "Sin conexión con el servidor. Reintentando…", true);
        });
    }

    private static void failure(Site site, Context context, Exception exception) {
        LOGGER.log(ERROR, "Request failed", exception);
        site.showFailure(context, 503, "No se ha podido completar. Inténtalo de nuevo en unos segundos.", false);
    }
}
