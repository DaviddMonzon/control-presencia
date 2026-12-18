package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.usecases.DeleteAlertUseCase;

public class DeleteAlertEndPoint implements Handler {
    private final DeleteAlertUseCase useCase;

    public DeleteAlertEndPoint(DeleteAlertUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(context.pathParam("id"));
        context.status(204);
    }
}
