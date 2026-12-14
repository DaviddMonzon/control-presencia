package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrieveAllPresencesUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.PresenceDto;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.Fields.date;

public class RetrieveAllPresencesEndPoint implements Handler {
    private final RetrieveAllPresencesUseCase useCase;

    public RetrieveAllPresencesEndPoint(RetrieveAllPresencesUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(result(context)));
    }

    private Map<String, PresenceDto> result(Context context) {
        return PresenceDto.byEmployee(useCase.execute(date(context.queryParam("date"), "date")));
    }
}
