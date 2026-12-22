package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.ScheduleGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeBackend implements EmployeeGateway, ClockingGateway, PresenceGateway, ScheduleGateway {
    public static final Employee ANA = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty());
    public final List<Clocking> clockings = new ArrayList<>();
    public final List<ScheduledPeriod> periods = new ArrayList<>();
    public final Map<LocalDate, PresenceStatus> statuses = new HashMap<>();
    public Employee employee = ANA;
    public boolean isPresenceDown = false;

    @Override
    public Optional<Employee> find(String code) {
        return Optional.of(employee).filter(found -> found.code().equals(code));
    }

    @Override
    public List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to) {
        return clockings.stream().filter(clocking -> !clocking.time().isBefore(from) && clocking.time().isBefore(to)).toList();
    }

    @Override
    public void register(String code, Clocking clocking) {
        if (!clockings.isEmpty() && clockings.getLast().type() == clocking.type()) throw new ClockingAlreadyRegisteredException(code);
        clockings.add(clocking);
    }

    @Override
    public PresenceStatus statusOf(String code, LocalDate date) {
        if (isPresenceDown) throw new BackendException("Presence is down", null);
        return statuses.getOrDefault(date, PresenceStatus.EXPECTED);
    }

    @Override
    public List<ScheduledPeriod> periodsOf(String code, LocalDate from, LocalDate to) {
        if (isPresenceDown) throw new BackendException("Schedule is down", null);
        return periods;
    }
}
