package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class RetrieveDayUseCase {
    private final EmployeeGateway employees;
    private final PresenceGateway presence;

    public RetrieveDayUseCase(EmployeeGateway employees, PresenceGateway presence) {
        this.employees = employees;
        this.presence = presence;
    }

    public List<EmployeePresence> execute(LocalDate date, EmployeeFilter filter) {
        Map<String, Presence> presences = presence.on(date);
        return employees.all().stream().filter(employee -> presences.containsKey(employee.code())).filter(filter::accepts)
                .map(employee -> new EmployeePresence(employee, presences.get(employee.code())))
                .sorted(Comparator.comparing((EmployeePresence row) -> row.presence().status()).thenComparing(row -> row.employee().code())).toList();
    }
}
