package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

public class RegisterOfflineClockingUseCase {
    private static final Duration CLOCK_TOLERANCE = Duration.ofMinutes(5);
    private final ClockingRegistration registration;
    private final Clock clock;

    public RegisterOfflineClockingUseCase(ClockingRegistration registration, Clock clock) {
        this.registration = registration;
        this.clock = clock;
    }

    public String execute(Clocking clocking) {
        if (clocking.origin() != TERMINAL) throw new IllegalArgumentException("Only terminals can send the clocking time");
        if (clocking.time().isAfter(LocalDateTime.now(clock).plus(CLOCK_TOLERANCE))) throw new FutureClockingException(clocking);
        return registration.register(clocking);
    }
}
