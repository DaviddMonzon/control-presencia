package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Presence;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Gatherers.mapConcurrent;

public class RetrieveAllPresencesUseCase {
    private static final int MAX_CONCURRENT = 16;
    private final EmployeeGateway employees;
    private final RetrievePresenceUseCase presence;

    public RetrieveAllPresencesUseCase(EmployeeGateway employees, RetrievePresenceUseCase presence) {
        this.employees = employees;
        this.presence = presence;
    }

    public Map<String, Presence> execute(LocalDate date) {
        return employees.codes().stream()
                .gather(mapConcurrent(MAX_CONCURRENT, code -> presenceOf(code, date).map(found -> Map.entry(code, found))))
                .flatMap(Optional::stream)
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, TreeMap::new));
    }

    private Optional<Presence> presenceOf(String code, LocalDate date) {
        try {
            return Optional.of(presence.execute(code, date));
        } catch (InactiveEmployeeException | ScheduleNotAssignedException | AssignedScheduleNotFoundException e) {
            return Optional.empty();
        }
    }
}
