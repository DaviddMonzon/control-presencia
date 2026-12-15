package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static java.util.stream.Collectors.toMap;

public class RetrieveIncidentsUseCase {
    private final EmployeeGateway employees;
    private final RetrievePresenceReportUseCase report;

    public RetrieveIncidentsUseCase(EmployeeGateway employees, RetrievePresenceReportUseCase report) {
        this.employees = employees;
        this.report = report;
    }

    public Map<String, List<Incident>> execute(LocalDate from, LocalDate to) {
        return employees.codes().stream().map(code -> Map.entry(code, incidentsOf(code, from, to)))
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, TreeMap::new));
    }

    private List<Incident> incidentsOf(String code, LocalDate from, LocalDate to) {
        try {
            return report.execute(code, from, to).incidents();
        } catch (AssignedScheduleNotFoundException e) {
            return List.of();
        }
    }
}
