package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeeForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;

import java.util.Map;

public class EmployeesEndPoint implements Handler {
    private final EmployeesView view;
    private final Site site;

    public EmployeesEndPoint(EmployeesView view, Site site) {
        this.view = view;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        view.show(context, query, query.get("selected").equals("new") ? EmployeeForm.empty(site.today()) : null, Map.of(), site.today().toString());
    }
}
