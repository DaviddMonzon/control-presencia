package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveCurrentSchedulesUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Choice;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Departments;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeeForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeePanel;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeeRow;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeesPage;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Holders;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Page;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Pager;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.SpanishText;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class EmployeesView {
    private static final String ACTIVE = "Activos";
    private static final String FORMER = "De baja";
    private final EmployeeGateway employees;
    private final RetrieveCurrentSchedulesUseCase schedules;
    private final Site site;

    public EmployeesView(EmployeeGateway employees, RetrieveCurrentSchedulesUseCase schedules, Site site) {
        this.employees = employees;
        this.schedules = schedules;
        this.site = site;
    }

    public void show(Context context, Query query, EmployeeForm form, Map<String, String> errors, String lastDay) {
        List<Employee> everybody = employees.all();
        List<Employee> shown = everybody.stream().filter(new EmployeeFilter(query.get("text"), query.get("department"))::accepts)
                .filter(employee -> hasSituation(employee, query.get("situation"))).sorted(Comparator.comparing(Employee::code)).toList();
        Page<Employee> page = Page.of(shown, query.page());
        Map<String, CurrentSchedule> current = schedules.execute(page.items(), site.today());
        site.show(context, "employees", new EmployeesPage(everybody.size(), query.get("text"), Departments.of(everybody, query.get("department")),
                Choice.of(List.of(ACTIVE, FORMER), query.get("situation")), countOf(shown), page.items().stream().map(employee -> EmployeeRow.of(employee, current.get(employee.code()), site.today(), query)).toList(),
                Pager.of(page, query), query.linkTo("selected", "new"), query.linkTo("selected", ""), panelOf(everybody, query.get("selected"), lastDay, errors.getOrDefault("lastDay", "")),
                form, form == null ? List.of() : Departments.of(everybody, form.department()), form != null && (everybody.isEmpty() || form.department().equals(EmployeeForm.NEW_DEPARTMENT)), errors));
    }

    private EmployeePanel panelOf(List<Employee> everybody, String selected, String lastDay, String error) {
        return everybody.stream().filter(employee -> employee.code().equalsIgnoreCase(selected)).findFirst()
                .map(employee -> EmployeePanel.of(employee, schedules.execute(List.of(employee), site.today()).get(employee.code()), new Holders(everybody), lastDay, error)).orElse(null);
    }

    private boolean hasSituation(Employee employee, String situation) {
        return situation.isEmpty() || isFormer(employee) == situation.equals(FORMER);
    }

    private boolean isFormer(Employee employee) {
        return employee.leftOn().filter(site.today()::isAfter).isPresent();
    }

    private String countOf(List<Employee> shown) {
        long former = shown.stream().filter(this::isFormer).count();
        return SpanishText.counted((int) (shown.size() - former), "activo", "activos") + " · " + former + " de baja";
    }
}
