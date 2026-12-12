package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RetrieveEmployeeClockingsUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingDto;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.dateTime;

public class RetrieveEmployeeClockingsEndPoint implements Handler {
    private final RetrieveEmployeeClockingsUseCase useCase;

    public RetrieveEmployeeClockingsEndPoint(RetrieveEmployeeClockingsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(ClockingDto.allFrom(clockingsOf(context))));
    }

    private Map<String, Clocking> clockingsOf(Context context) {
        return useCase.execute(context.pathParam("code"),
                dateTime(context.queryParam("from"), "from"), dateTime(context.queryParam("to"), "to"));
    }
}
