package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.usecases.VerifyChainsUseCase;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.FilterForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Page;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Pager;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.RecordRow;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.RecordsPage;

import java.time.YearMonth;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RecordsEndPoint implements Handler {
    private static final String EVERYBODY = "all";
    private final VerifyChainsUseCase useCase;
    private final EmployeeGateway employees;
    private final Site site;

    public RecordsEndPoint(VerifyChainsUseCase useCase, EmployeeGateway employees, Site site) {
        this.useCase = useCase;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        List<Employee> everybody = employees.all();
        EmployeeFilter filter = FilterForm.filterOf(query);
        List<Employee> shown = everybody.stream().filter(filter::accepts).sorted(Comparator.comparing(Employee::code)).toList();
        site.show(context, "records", pageOf(query, FilterForm.of(filter, everybody), shown, useCase.execute(codesToCheck(query, shown))));
    }

    private RecordsPage pageOf(Query query, FilterForm filter, List<Employee> shown, Map<String, Optional<ClockingChain>> chains) {
        List<RecordRow> rows = shown.stream().map(employee -> RecordRow.of(employee, chains, monthOf(query), query))
                .sorted(Comparator.comparing(row -> !isBroken(row))).toList();
        Page<RecordRow> page = Page.of(rows, query.page());
        return new RecordsPage(monthOf(query), YearMonth.from(site.today()).toString(), filter, query.get("check"), shown.size() == 1 ? "1 empleado" : shown.size() + " empleados",
                query.with("check", EVERYBODY).toString(), shown.size() == 1 ? "Comprobar" : "Comprobar los " + shown.size(), page.items(), Pager.of(page, query),
                rows.stream().filter(RecordsEndPoint::isBroken).toList(), !chains.isEmpty() && rows.stream().filter(row -> chains.containsKey(row.code())).allMatch(RecordRow::intact));
    }

    private static List<String> codesToCheck(Query query, List<Employee> shown) {
        List<String> codes = shown.stream().map(Employee::code).toList();
        return query.get("check").equals(EVERYBODY) ? codes : codes.stream().filter(Arrays.asList(query.get("check").split(","))::contains).toList();
    }

    private static boolean isBroken(RecordRow row) {
        return row.checked() && !row.intact();
    }

    private String monthOf(Query query) {
        return query.get("month").matches("\\d{4}-(0[1-9]|1[0-2])") ? query.get("month") : YearMonth.from(site.today()).toString();
    }
}
