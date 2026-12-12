package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.Employment;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class RegisterClockingUseCase {
    private static final Duration CLOCK_TOLERANCE = Duration.ofMinutes(5);
    private final ClockingStore store;
    private final EmployeeGateway employees;
    private final Clock clock;

    public RegisterClockingUseCase(ClockingStore store, EmployeeGateway employees, Clock clock) {
        this.store = store;
        this.employees = employees;
        this.clock = clock;
    }

    public String execute(Clocking clocking) {
        if (clocking.time().isAfter(LocalDateTime.now(clock).plus(CLOCK_TOLERANCE))) throw new FutureClockingException(clocking);
        checkEmploymentOf(clocking);
        return save(clocking);
    }

    private void checkEmploymentOf(Clocking clocking) {
        Employment employment = employees.employmentOf(clocking.employee())
                .orElseThrow(() -> new EmployeeNotFoundException(clocking.employee()));
        if (!employment.covers(clocking.time().toLocalDate()))
            throw new InactiveEmployeeException(clocking.employee(), clocking.time().toLocalDate());
    }

    private synchronized String save(Clocking clocking) {
        if (!clocking.canFollow(store.lastOf(clocking.employee()))) throw new IncoherentClockingException(clocking);
        String id = UUID.randomUUID().toString();
        store.save(id, clocking);
        return id;
    }
}
