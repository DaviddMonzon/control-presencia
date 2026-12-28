package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.domain.OpenEntry;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.clockingapp.architecture.model.Workday;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.PresenceGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.ScheduleGateway;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RetrieveWorkdayUseCase {
    private final ActiveEmployees employees;
    private final ClockingGateway clockings;
    private final PresenceGateway presence;
    private final ScheduleGateway schedules;
    private final Clock clock;

    public RetrieveWorkdayUseCase(ActiveEmployees employees, ClockingGateway clockings, PresenceGateway presence,
                                  ScheduleGateway schedules, Clock clock) {
        this.employees = employees;
        this.clockings = clockings;
        this.presence = presence;
        this.schedules = schedules;
        this.clock = clock;
    }

    public Workday execute(String code) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        Employee employee = employees.find(code, today);
        List<Clocking> recent = clockings.clockingsBetween(employee.code(), today.minusDays(1).atStartOfDay(), today.plusDays(1).atStartOfDay());
        List<ScheduledPeriod> scheduled = OptionalAnswer.of(() -> schedules.periodsOf(employee.code(), today.minusDays(1), today.plusDays(1))).orElse(List.of());
        Optional<Clocking> openEntry = new OpenEntry(recent, scheduled).at(now);
        if (openEntry.isEmpty() && !employee.isActiveOn(today)) throw new ClockingNotAllowedException(code);
        return workdayOf(employee, now, openEntry, scheduled, recent);
    }

    private Workday workdayOf(Employee employee, LocalDateTime now, Optional<Clocking> openEntry, List<ScheduledPeriod> scheduled, List<Clocking> recent) {
        LocalDate date = openEntry.map(entry -> entry.time().toLocalDate()).orElse(now.toLocalDate());
        return new Workday(employee, now, openEntry, OptionalAnswer.of(() -> presence.statusOf(employee.code(), date)),
                scheduled.stream().filter(period -> period.startsOn(date)).toList(),
                recent.stream().filter(clocking -> !clocking.time().toLocalDate().isBefore(date)).toList());
    }
}
