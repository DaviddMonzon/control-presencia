package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.util.Optional;
import java.util.UUID;

import static java.util.Comparator.comparing;

public class RegisterClockingUseCase {
    private final ClockingStore store;
    private final EmployeeGateway employees;

    public RegisterClockingUseCase(ClockingStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public synchronized String execute(Clocking clocking) {
        if (!employees.exists(clocking.employee())) throw new EmployeeNotFoundException(clocking.employee());
        if (!clocking.canFollow(lastOf(clocking.employee()))) throw new IncoherentClockingException(clocking);
        String id = UUID.randomUUID().toString();
        store.save(id, clocking);
        return id;
    }

    private Optional<Clocking> lastOf(String employee) {
        return store.all().values().stream()
                .filter(clocking -> clocking.isOf(employee))
                .max(comparing(Clocking::time));
    }
}
