package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.NewSchedulePage;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.ScheduleForm;

import java.util.Map;

public class NewScheduleEndPoint implements Handler {
    private final Site site;

    public NewScheduleEndPoint(Site site) {
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        site.show(context, "new-schedule", NewSchedulePage.of(ScheduleForm.empty(site.today()), Map.of()));
    }
}
