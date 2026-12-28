package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.RetrieveHolidaysUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.HolidayDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveHolidaysEndPoint implements Handler {
    private final RetrieveHolidaysUseCase useCase;

    public RetrieveHolidaysEndPoint(RetrieveHolidaysUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute(context.pathParam("id")).stream().map(HolidayDto::from).toList()));
    }
}
