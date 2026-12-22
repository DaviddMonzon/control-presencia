package software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RetrieveLastClockingUseCase;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.ConfirmationPage;

import java.util.Optional;

public class ConfirmationEndPoint implements Handler {
    private final RetrieveLastClockingUseCase useCase;
    private final Kiosk kiosk;

    public ConfirmationEndPoint(RetrieveLastClockingUseCase useCase, Kiosk kiosk) {
        this.useCase = useCase;
        this.kiosk = kiosk;
    }

    @Override
    public void handle(Context context) {
        Optional.ofNullable(context.queryParam("code")).filter(code -> !code.isBlank()).flatMap(useCase::execute).map(ConfirmationPage::of)
                .ifPresentOrElse(page -> kiosk.show(context, "confirmation", page), () -> context.redirect("/"));
    }
}
