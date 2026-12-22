package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class RetrieveIncidentsUseCase {
    private final EmployeeGateway employees;
    private final PresenceGateway presence;

    public RetrieveIncidentsUseCase(EmployeeGateway employees, PresenceGateway presence) {
        this.employees = employees;
        this.presence = presence;
    }

    public List<EmployeeIncident> execute(Period period, EmployeeFilter filter) {
        Map<String, List<Incident>> incidents = presence.incidentsIn(period);
        return employees.all().stream().filter(filter::accepts)
                .flatMap(employee -> incidents.getOrDefault(employee.code(), List.of()).stream().map(incident -> new EmployeeIncident(employee, incident)))
                .sorted(Comparator.comparing((EmployeeIncident row) -> row.incident().time()).reversed()).toList();
    }
}
