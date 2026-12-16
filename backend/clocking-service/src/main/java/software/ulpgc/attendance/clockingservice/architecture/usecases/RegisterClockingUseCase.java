package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;

import java.time.Clock;
import java.time.LocalDateTime;

public class RegisterClockingUseCase {
    private final ClockingRegistration registration;
    private final Clock clock;

    public RegisterClockingUseCase(ClockingRegistration registration, Clock clock) {
        this.registration = registration;
        this.clock = clock;
    }

    public String execute(String employee, ClockingType type, ClockingOrigin origin) {
        return registration.register(new Clocking(employee, LocalDateTime.now(clock), type, origin));
    }
}
