package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.CreateHolidayUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.HolidayDto;

import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateHolidayEndPoint implements Handler {
    private final CreateHolidayUseCase useCase;

    public CreateHolidayEndPoint(CreateHolidayUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        Holiday holiday = holidayOf(context);
        useCase.execute(context.pathParam("id"), holiday);
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(HolidayDto.from(holiday)));
    }

    private static Holiday holidayOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), HolidayDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing holiday"))
                .toHoliday();
    }
}
