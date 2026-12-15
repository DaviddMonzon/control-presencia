package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.time.LocalDateTime;
import java.util.Map;

public class RetrieveEmployeeClockingsUseCase {
    private final ClockingStore store;
    private final EmployeeGateway employees;

    public RetrieveEmployeeClockingsUseCase(ClockingStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public Map<String, Clocking> execute(String code, LocalDateTime from, LocalDateTime to) {
        if (!to.isAfter(from)) throw new IllegalArgumentException("Period ends before it starts: " + from + " - " + to);
        if (employees.employmentOf(code).isEmpty()) throw new EmployeeNotFoundException(code);
        return store.of(code, from, to);
    }
}
