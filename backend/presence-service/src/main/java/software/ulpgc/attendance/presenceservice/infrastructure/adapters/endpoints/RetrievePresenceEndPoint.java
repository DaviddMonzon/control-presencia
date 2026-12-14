package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.PresenceDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.Fields.date;

public class RetrievePresenceEndPoint implements Handler {
    private final RetrievePresenceUseCase useCase;

    public RetrievePresenceEndPoint(RetrievePresenceUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(result(context)));
    }

    private PresenceDto result(Context context) {
        return PresenceDto.from(useCase.execute(context.pathParam("code"), date(context.queryParam("date"), "date")));
    }
}
