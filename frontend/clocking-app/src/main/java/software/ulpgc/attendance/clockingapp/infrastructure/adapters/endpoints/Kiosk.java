package software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.HomePage;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.Templates;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

public class Kiosk {
    private final Templates templates = new Templates();
    private final Clock clock;

    public Kiosk(Clock clock) {
        this.clock = clock;
    }

    public void show(Context context, String template, Object page) {
        context.header("Cache-Control", "no-store").html(templates.render(template, page, Map.of()));
    }

    public void showHome(Context context) {
        show(context, "home", home());
    }

    public void showError(Context context, int status, String code, String message) {
        show(context.status(status), "home", home().withError(code, message));
    }

    public void showFailure(Context context, String message) {
        show(context.status(503), "home", home().withFailure(message));
    }

    private HomePage home() {
        return HomePage.at(LocalDateTime.now(clock));
    }
}
