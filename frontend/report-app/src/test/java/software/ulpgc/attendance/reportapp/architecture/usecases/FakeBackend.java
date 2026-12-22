package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.ports.AlertGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.PresenceGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.ScheduleGateway;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeBackend implements EmployeeGateway, PresenceGateway, ClockingGateway, ScheduleGateway {
    public static final Employee ANA = new Employee("0101", "Ana", "Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty());
    public static final Employee MARTA = new Employee("0201", "Marta", "Rivero", "Restaurante", LocalDate.of(2025, 5, 15), Optional.empty());
    public final List<Employee> employees = new ArrayList<>(List.of(ANA, MARTA));
    public final Map<String, Presence> presences = new HashMap<>();
    public final Map<String, List<Incident>> incidents = new HashMap<>();
    public final List<Alert> alerts = new ArrayList<>();
    public final List<Clocking> clockings = new ArrayList<>();
    public final Map<String, ClockingChain> chains = new HashMap<>();
    public boolean isBrokerDown = false;

    public static Presence presence(LocalDate date, PresenceStatus status, int scheduled, int worked, Incident... incidents) {
        return new Presence(date, status, Duration.ofHours(scheduled), Duration.ofHours(worked), Duration.ofHours(worked - scheduled), List.of(incidents));
    }

    @Override
    public List<Employee> all() {
        return employees;
    }

    @Override
    public Optional<Employee> find(String code) {
        return employees.stream().filter(employee -> employee.code().equals(code)).findFirst();
    }

    @Override
    public Map<String, Presence> on(LocalDate date) {
        return presences;
    }

    @Override
    public PresenceReport reportOf(String code, Period period) {
        return new PresenceReport(Duration.ofHours(7), Duration.ofHours(6), Duration.ZERO, Duration.ofHours(-1), presences.containsKey(code) ? List.of(presences.get(code)) : List.of());
    }

    @Override
    public Map<String, List<Incident>> incidentsIn(Period period) {
        return incidents;
    }

    @Override
    public List<Clocking> clockingsBetween(String code, LocalDate from, LocalDate to) {
        return clockings;
    }

    @Override
    public ClockingChain chainOf(String code) {
        return Optional.ofNullable(chains.get(code)).orElseThrow(() -> new BackendException("No chain", null));
    }

    @Override
    public String csvOf(String code, YearMonth month) {
        return "id,employee\r\n" + month + "," + code + "\r\n";
    }

    @Override
    public Map<String, String> namesOf(List<String> codes, LocalDate date) {
        return Map.of("0101", "Oficina");
    }

    public AlertGateway alertGateway() {
        return new AlertGateway() {
            @Override
            public List<Alert> all() {
                if (isBrokerDown) throw new BackendException("Broker is down", null);
                return List.copyOf(alerts);
            }

            @Override
            public void dismiss(String id) {
                alerts.removeIf(alert -> alert.id().equals(id));
            }
        };
    }
}
