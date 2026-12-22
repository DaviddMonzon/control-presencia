package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.ports.ClockingGateway;

import java.time.Clock;
import java.time.LocalDateTime;

import static java.time.temporal.ChronoUnit.SECONDS;

public class RegisterClockingUseCase {
    private final ActiveEmployees employees;
    private final ClockingGateway clockings;
    private final Clock clock;

    public RegisterClockingUseCase(ActiveEmployees employees, ClockingGateway clockings, Clock clock) {
        this.employees = employees;
        this.clockings = clockings;
        this.clock = clock;
    }

    public void execute(String code, ClockingType type) {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(SECONDS);
        clockings.register(employees.find(code, now.toLocalDate()).code(), new Clocking(now, type));
    }
}
