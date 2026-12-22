package software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RetrieveWorkdayUseCase;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.WorkdayPage;

import java.util.Optional;

public class WorkdayEndPoint implements Handler {
    private final RetrieveWorkdayUseCase useCase;
    private final Kiosk kiosk;

    public WorkdayEndPoint(RetrieveWorkdayUseCase useCase, Kiosk kiosk) {
        this.useCase = useCase;
        this.kiosk = kiosk;
    }

    @Override
    public void handle(Context context) {
        String code = Optional.ofNullable(context.queryParam("code")).map(String::strip).orElse("");
        if (code.isEmpty()) context.redirect("/");
        else kiosk.show(context, "workday", WorkdayPage.of(useCase.execute(code), ""));
    }
}
