package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RetrieveClockingChainUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingChainDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveClockingChainEndPoint implements Handler {
    private final RetrieveClockingChainUseCase useCase;

    public RetrieveClockingChainEndPoint(RetrieveClockingChainUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(ClockingChainDto.from(useCase.execute(context.pathParam("code")))));
    }
}
