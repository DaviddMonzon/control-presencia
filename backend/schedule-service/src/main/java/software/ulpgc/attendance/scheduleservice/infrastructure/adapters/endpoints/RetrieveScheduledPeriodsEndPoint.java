package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.RetrieveScheduledPeriodsUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.ScheduledPeriodDto;

import java.time.LocalDateTime;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveScheduledPeriodsEndPoint implements Handler {
    private final RetrieveScheduledPeriodsUseCase useCase;

    public RetrieveScheduledPeriodsEndPoint(RetrieveScheduledPeriodsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute(context.pathParam("id"), dateTimeOf(context, "from"), dateTimeOf(context, "to")).stream()
                .map(ScheduledPeriodDto::from)
                .toList()));
    }

    private static LocalDateTime dateTimeOf(Context context, String name) {
        return Optional.ofNullable(context.queryParam(name))
                .map(LocalDateTime::parse)
                .orElseThrow(() -> new IllegalArgumentException("Missing " + name));
    }
}
