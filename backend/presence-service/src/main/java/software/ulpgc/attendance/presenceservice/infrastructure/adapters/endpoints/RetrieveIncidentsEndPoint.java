package software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrieveIncidentsUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.IncidentDto;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static java.util.stream.Collectors.toCollection;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.Fields.date;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.Fields.oneOf;

public class RetrieveIncidentsEndPoint implements Handler {
    private final RetrieveIncidentsUseCase useCase;

    public RetrieveIncidentsEndPoint(RetrieveIncidentsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(result(context)));
    }

    private Map<String, List<IncidentDto>> result(Context context) {
        return IncidentDto.byEmployee(useCase.execute(date(context.queryParam("from"), "from"),
                date(context.queryParam("to"), "to"), typesOf(context.queryParams("type"))));
    }

    private static Set<IncidentType> typesOf(List<String> values) {
        if (values.isEmpty()) return EnumSet.allOf(IncidentType.class);
        return values.stream().map(value -> oneOf(IncidentType.class, value, "type"))
                .collect(toCollection(() -> EnumSet.noneOf(IncidentType.class)));
    }
}
