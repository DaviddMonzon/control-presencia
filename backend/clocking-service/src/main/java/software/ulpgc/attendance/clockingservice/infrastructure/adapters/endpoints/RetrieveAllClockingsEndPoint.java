package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RetrieveAllClockingsUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveAllClockingsEndPoint implements Handler {
    private final RetrieveAllClockingsUseCase useCase;

    public RetrieveAllClockingsEndPoint(RetrieveAllClockingsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(ClockingDto.allFrom(useCase.execute())));
    }
}
