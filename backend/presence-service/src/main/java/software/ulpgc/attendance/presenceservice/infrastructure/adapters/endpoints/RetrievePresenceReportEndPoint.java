package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceReportUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.PresenceReportDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.Fields.date;

public class RetrievePresenceReportEndPoint implements Handler {
    private final RetrievePresenceReportUseCase useCase;

    public RetrievePresenceReportEndPoint(RetrievePresenceReportUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(result(context)));
    }

    private PresenceReportDto result(Context context) {
        return PresenceReportDto.from(useCase.execute(context.pathParam("code"),
                date(context.queryParam("from"), "from"), date(context.queryParam("to"), "to")));
    }
}
