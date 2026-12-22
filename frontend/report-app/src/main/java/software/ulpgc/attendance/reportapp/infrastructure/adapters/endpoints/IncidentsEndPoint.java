package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveIncidentsUseCase;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.FilterForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.IncidentsPage;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.PeriodForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Query;

import java.util.List;

public class IncidentsEndPoint implements Handler {
    private static final int WEEK = 7;
    private final RetrieveIncidentsUseCase useCase;
    private final EmployeeGateway employees;
    private final Site site;

    public IncidentsEndPoint(RetrieveIncidentsUseCase useCase, EmployeeGateway employees, Site site) {
        this.useCase = useCase;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        PeriodForm period = PeriodForm.of(query, site.today().minusDays(WEEK - 1), site.today());
        EmployeeFilter filter = FilterForm.filterOf(query);
        List<EmployeeIncident> incidents = period.isValid() ? useCase.execute(period.period(), filter) : List.of();
        site.show(context, "incidents", IncidentsPage.of(period, FilterForm.of(filter, employees.all()), incidents, query));
    }
}
