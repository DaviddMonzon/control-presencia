package software.ulpgc.attendance.reportapp.infrastructure;

import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.attendance.reportapp.architecture.ports.UnreachableBackendException;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints.Site;

import java.time.format.DateTimeParseException;

import static java.lang.System.Logger.Level.ERROR;
import static java.lang.System.Logger.Level.WARNING;

public class ErrorPages {
    private static final System.Logger LOGGER = System.getLogger(ErrorPages.class.getName());

    public static void registerIn(JavalinConfig config, Site site) {
        config.routes.exception(Exception.class, (exception, context) -> failure(site, context, exception));
        config.routes.exception(HttpResponseException.class, (exception, context) -> context.status(exception.getStatus()).result(""));
        config.routes.exception(NotFoundResponse.class, (_, context) -> site.showMissing(context));
        config.routes.exception(DateTimeParseException.class, (exception, context) -> context.status(400).result("Esa fecha no existe."));
        config.routes.exception(UnreachableBackendException.class, (exception, context) -> {
            LOGGER.log(WARNING, exception.getMessage());
            site.showFailure(context, "Sin conexión con el servidor. Reintentando…", true);
        });
    }

    private static void failure(Site site, Context context, Exception exception) {
        LOGGER.log(ERROR, "Request failed", exception);
        site.showFailure(context, "No se ha podido completar. Inténtalo de nuevo en unos segundos.", false);
    }
}
