package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class FakeBackend {
    public static final Employee ANA = new Employee("0101", "Ana", "Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty());
    public static final Employee IVAN = new Employee("0402", "Iván", "Medina", "Urgencias", LocalDate.of(2026, 3, 1), Optional.of(LocalDate.of(2026, 11, 30)));
    public static final TimeSlot MORNING = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));
    public static final RegisteredSchedule OFFICE = new RegisteredSchedule("s1", new ContinuousSchedule("Oficina", EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), MORNING));
    public final List<Employee> employees = new ArrayList<>(List.of(ANA, IVAN));
    public final List<RegisteredSchedule> schedules = new ArrayList<>(List.of(OFFICE));
    public final List<ScheduledPeriod> periods = new ArrayList<>();
    public final List<Holiday> holidays = new ArrayList<>();
    public final List<Assignment> assignments = new ArrayList<>();
    public Optional<Refusal> refusal = Optional.empty();

    private void refuse() {
        refusal.ifPresent(reason -> {
            throw new RefusedException(reason, null);
        });
    }

    public EmployeeGateway employeeGateway() {
        return new EmployeeGateway() {
            @Override
            public List<Employee> all() {
                return List.copyOf(employees);
            }

            @Override
            public void create(Employee employee) {
                refuse();
                employees.add(employee);
            }

            @Override
            public void terminate(String code, LocalDate lastDay) {
                refuse();
                employees.replaceAll(each -> each.code().equals(code) ? new Employee(code, each.firstName(), each.lastName(), each.department(), each.hiredOn(), Optional.of(lastDay)) : each);
            }
        };
    }

    public ScheduleGateway scheduleGateway() {
        return new ScheduleGateway() {
            @Override
            public List<RegisteredSchedule> all() {
                return List.copyOf(schedules);
            }

            @Override
            public void create(Schedule schedule) {
                refuse();
                schedules.add(new RegisteredSchedule("s" + (schedules.size() + 1), schedule));
            }

            @Override
            public List<ScheduledPeriod> periodsOf(String id, LocalDate from, LocalDate to) {
                return periods;
            }

            @Override
            public void addHoliday(String id, Holiday holiday) {
                refuse();
                holidays.add(holiday);
            }

            @Override
            public List<Holiday> holidaysOf(String id) {
                return List.copyOf(holidays);
            }
        };
    }

    public AssignmentGateway assignmentGateway() {
        return new AssignmentGateway() {
            @Override
            public List<Assignment> all() {
                return List.copyOf(assignments);
            }

            @Override
            public void create(Assignment assignment) {
                refuse();
                assignments.add(assignment);
            }

            @Override
            public Optional<Assignment> applicableTo(String code, LocalDate date) {
                return assignments.stream().filter(assignment -> assignment.isActiveOn(date)).findFirst();
            }
        };
    }
}
