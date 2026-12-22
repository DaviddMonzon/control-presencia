package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.DismissAlertsUseCase;

import java.util.Optional;

public class DismissAlertsEndPoint implements Handler {
    private final DismissAlertsUseCase useCase;

    public DismissAlertsEndPoint(DismissAlertsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(context.formParams("id"));
        context.redirect(Optional.ofNullable(context.formParam("back")).filter(back -> back.startsWith("/day")).orElse("/day"), HttpStatus.SEE_OTHER);
    }
}
