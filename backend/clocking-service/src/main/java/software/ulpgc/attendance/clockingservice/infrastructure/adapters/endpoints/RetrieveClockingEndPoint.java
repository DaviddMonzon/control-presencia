package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RetrieveClockingUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveClockingEndPoint implements Handler {
    private final RetrieveClockingUseCase useCase;

    public RetrieveClockingEndPoint(RetrieveClockingUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String id = context.pathParam("id");
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(ClockingDto.from(id, useCase.execute(id))));
    }
}
