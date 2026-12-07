package software.ulpgc.attendance.schedule.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.schedule.architecture.usecases.RetrieveScheduledPeriodsUseCase;
import software.ulpgc.attendance.schedule.infrastructure.adapters.dtos.ScheduledPeriodDto;

import java.time.LocalDate;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveScheduledPeriodsEndPoint implements Handler {
    private final RetrieveScheduledPeriodsUseCase useCase;

    public RetrieveScheduledPeriodsEndPoint(RetrieveScheduledPeriodsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute(context.pathParam("id"), dateOf(context)).stream()
                .map(ScheduledPeriodDto::from)
                .toList()));
    }

    private static LocalDate dateOf(Context context) {
        return Optional.ofNullable(context.queryParam("date"))
                .map(LocalDate::parse)
                .orElseThrow(() -> new IllegalArgumentException("Missing date"));
    }
}
