package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.RegisteredClocking;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class RetrieveLastClockingUseCase {
    private final ActiveEmployees employees;
    private final ClockingGateway clockings;
    private final PresenceGateway presence;
    private final Clock clock;

    public RetrieveLastClockingUseCase(ActiveEmployees employees, ClockingGateway clockings, PresenceGateway presence, Clock clock) {
        this.employees = employees;
        this.clockings = clockings;
        this.presence = presence;
        this.clock = clock;
    }

    public Optional<RegisteredClocking> execute(String code) {
        LocalDate today = LocalDate.now(clock);
        Employee employee = employees.find(code, today);
        List<Clocking> recent = clockings.clockingsBetween(employee.code(), today.minusDays(1).atStartOfDay(), today.plusDays(1).atStartOfDay());
        return latestOf(recent).map(last -> new RegisteredClocking(employee, last, statusOf(employee, dayOf(last, recent))));
    }

    private Optional<PresenceStatus> statusOf(Employee employee, LocalDate date) {
        return OptionalAnswer.of(() -> presence.statusOf(employee.code(), date));
    }

    private static LocalDate dayOf(Clocking last, List<Clocking> recent) {
        if (last.isIn()) return last.time().toLocalDate();
        return latestOf(recent.stream().filter(Clocking::isIn).toList()).orElse(last).time().toLocalDate();
    }

    private static Optional<Clocking> latestOf(List<Clocking> clockings) {
        return clockings.stream().max(Comparator.comparing(Clocking::time));
    }
}
