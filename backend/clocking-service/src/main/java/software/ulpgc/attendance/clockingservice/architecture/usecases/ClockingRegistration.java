package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.Employment;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingPublisher;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.util.Optional;
import java.util.UUID;

public class ClockingRegistration {
    private final ClockingStore store;
    private final EmployeeGateway employees;
    private final ClockingPublisher publisher;

    public ClockingRegistration(ClockingStore store, EmployeeGateway employees, ClockingPublisher publisher) {
        this.store = store;
        this.employees = employees;
        this.publisher = publisher;
    }

    public String register(Clocking clocking) {
        Clocking registered = ofActiveEmployee(clocking);
        String id = save(registered);
        publisher.publish(id, registered);
        return id;
    }

    private Clocking ofActiveEmployee(Clocking clocking) {
        Employment employment = employees.employmentOf(clocking.employee())
                .orElseThrow(() -> new EmployeeNotFoundException(clocking.employee()));
        if (!employment.covers(clocking.time().toLocalDate()))
            throw new InactiveEmployeeException(clocking.employee(), clocking.time().toLocalDate());
        return clocking.by(employment.employee());
    }

    private synchronized String save(Clocking clocking) {
        Optional<Clocking> previous = store.previousOf(clocking.employee(), clocking.time());
        Optional<Clocking> next = store.nextOf(clocking.employee(), clocking.time());
        if (!clocking.fitsBetween(previous, next)) throw new IncoherentClockingException(clocking);
        SealedClocking sealed = SealedClocking.of(UUID.randomUUID().toString(), clocking,
                store.lastOf(clocking.employee()).map(SealedClocking::seal).orElse(Seal.initial()));
        store.save(sealed);
        return sealed.id();
    }
}
