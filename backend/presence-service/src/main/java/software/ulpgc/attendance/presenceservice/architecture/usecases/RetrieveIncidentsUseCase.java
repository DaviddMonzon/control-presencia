package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Gatherers.mapConcurrent;

public class RetrieveIncidentsUseCase {
    private static final int MAX_CONCURRENT = 16;
    private final EmployeeGateway employees;
    private final RetrievePresenceReportUseCase report;

    public RetrieveIncidentsUseCase(EmployeeGateway employees, RetrievePresenceReportUseCase report) {
        this.employees = employees;
        this.report = report;
    }

    public Map<String, List<Incident>> execute(LocalDate from, LocalDate to, Set<IncidentType> types) {
        return employees.codes().stream()
                .gather(mapConcurrent(MAX_CONCURRENT, code -> Map.entry(code, incidentsOf(code, from, to, types))))
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, TreeMap::new));
    }

    private List<Incident> incidentsOf(String code, LocalDate from, LocalDate to, Set<IncidentType> types) {
        try {
            return report.execute(code, from, to).incidents().stream().filter(incident -> types.contains(incident.type())).toList();
        } catch (AssignedScheduleNotFoundException e) {
            return List.of();
        }
    }
}
