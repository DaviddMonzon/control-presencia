package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.FailurePage;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Notice;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.SpanishText;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Tab;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Templates;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class Site {
    private static final Map<String, String> TABS = new LinkedHashMap<>();
    private final Templates templates = new Templates();
    private final Clock clock;

    static {
        TABS.put("/schedules", "Horarios");
        TABS.put("/assignments", "Asignaciones");
        TABS.put("/employees", "Empleados");
    }

    public Site(Clock clock) {
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public void show(Context context, String template, Object page) {
        context.header("Cache-Control", "no-store").html(templates.render(template, page, frameOf(context, false)));
    }

    public void showMissing(Context context) {
        show(context.status(404), "missing", Map.of());
    }

    public void showFailure(Context context, int status, String message, boolean retries) {
        context.status(status).html(templates.render("failure", new FailurePage(message), frameOf(context, retries && context.method() == HandlerType.GET)));
    }

    private Map<String, Object> frameOf(Context context, boolean retries) {
        return Map.of("module", "Administración", "style", "admin", "script", "admin", "notice", Notice.of(context.path(), Query.of(context).get("created")), "retries", retries,
                "now", SpanishText.capitalized(SpanishText.date(LocalDateTime.now(clock), "EEEE d MMM · HH:mm")),
                "tabs", TABS.entrySet().stream().map(tab -> new Tab(tab.getValue(), tab.getKey(), context.path().startsWith(tab.getKey()))).toList());
    }
}
