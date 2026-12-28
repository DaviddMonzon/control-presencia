package software.ulpgc.attendance.clockingapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingAlreadyRegisteredException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RegisterClockingUseCase;
import software.ulpgc.attendance.clockingapp.architecture.usecases.RetrieveWorkdayUseCase;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.SpanishTime;
import software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages.WorkdayPage;

import java.net.URLEncoder;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public class RegisterClockingEndPoint implements Handler {
    private final RegisterClockingUseCase registration;
    private final RetrieveWorkdayUseCase workdays;
    private final Kiosk kiosk;

    public RegisterClockingEndPoint(RegisterClockingUseCase registration, RetrieveWorkdayUseCase workdays, Kiosk kiosk) {
        this.registration = registration;
        this.workdays = workdays;
        this.kiosk = kiosk;
    }

    @Override
    public void handle(Context context) {
        String code = Optional.ofNullable(context.formParam("code")).orElse("");
        ClockingType type = "OUT".equals(context.formParam("type")) ? ClockingType.OUT : ClockingType.IN;
        try {
            registration.execute(code, type);
            context.redirect("/confirmation?code=" + URLEncoder.encode(code, UTF_8), HttpStatus.SEE_OTHER);
        } catch (ClockingAlreadyRegisteredException e) {
            Workday workday = workdays.execute(code);
            kiosk.show(context.status(409), "workday", WorkdayPage.of(workday, noticeOf(workday, type)));
        }
    }

    private static String noticeOf(Workday workday, ClockingType type) {
        String name = type == ClockingType.IN ? "Tu entrada" : "Tu salida";
        return workday.clockings().stream().filter(clocking -> clocking.type() == type).reduce((first, last) -> last)
                .map(clocking -> name + " ya estaba registrada a las " + SpanishTime.time(clocking.time()) + ".").orElse(name + " no se ha podido registrar.");
    }
}
