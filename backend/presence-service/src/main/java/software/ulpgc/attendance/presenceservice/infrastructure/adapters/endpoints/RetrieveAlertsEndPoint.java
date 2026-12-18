package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrieveAlertsUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.AlertDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveAlertsEndPoint implements Handler {
    private final RetrieveAlertsUseCase useCase;

    public RetrieveAlertsEndPoint(RetrieveAlertsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(AlertDto.allFrom(useCase.execute())));
    }
}
