package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.domain.ClockingSequence;
import software.ulpgc.attendance.presenceservice.architecture.domain.IncidentRules;
import software.ulpgc.attendance.presenceservice.architecture.model.*;
import software.ulpgc.attendance.presenceservice.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.presenceservice.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.presenceservice.architecture.ports.ScheduleGateway;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

public class RetrievePresenceUseCase {
    private final EmployeeGateway employees;
    private final AssignmentGateway assignments;
    private final ScheduleGateway schedules;
    private final ClockingGateway clockings;
    private final Duration tolerance;
    private final Clock clock;

    public RetrievePresenceUseCase(EmployeeGateway employees, AssignmentGateway assignments, ScheduleGateway schedules,
                                   ClockingGateway clockings, Duration tolerance, Clock clock) {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance: " + tolerance);
        this.employees = employees;
        this.assignments = assignments;
        this.schedules = schedules;
        this.clockings = clockings;
        this.tolerance = tolerance;
        this.clock = clock;
    }

    public Presence execute(String code, LocalDate date) {
        if (date.isAfter(LocalDate.now(clock))) throw new FutureDateException(date);
        Employment employment = employees.employmentOf(code).orElseThrow(() -> new EmployeeNotFoundException(code));
        if (!employment.covers(date)) throw new InactiveEmployeeException(code, date);
        String schedule = assignments.scheduleOf(code, date).orElseThrow(() -> new ScheduleNotAssignedException(code, date));
        return presenceOn(date, schedules.periodsBetween(schedule, from(date), to(date))
                        .orElseThrow(() -> new AssignedScheduleNotFoundException(schedule)),
                new ClockingSequence(clockings.clockingsBetween(code, from(date), to(date))));
    }

    private Presence presenceOn(LocalDate date, List<ScheduledPeriod> around, ClockingSequence sequence) {
        List<ScheduledPeriod> scheduled = around.stream().filter(period -> period.startsOn(date)).toList();
        List<WorkedPeriod> worked = sequence.workedOn(date, around);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Incident> incidents = Stream.concat(sequence.missingEntriesOn(date).stream(),
                new IncidentRules(tolerance, now).of(scheduled, worked).stream()).toList();
        return Presence.of(date, scheduled, worked, incidents, now);
    }

    private static LocalDateTime from(LocalDate date) {
        return date.minusDays(1).atStartOfDay();
    }

    private static LocalDateTime to(LocalDate date) {
        return date.plusDays(2).atStartOfDay();
    }
}
