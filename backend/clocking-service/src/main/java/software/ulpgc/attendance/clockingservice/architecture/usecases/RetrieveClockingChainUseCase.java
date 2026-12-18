package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

public class RetrieveClockingChainUseCase {
    private final ClockingStore store;
    private final EmployeeGateway employees;

    public RetrieveClockingChainUseCase(ClockingStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public ClockingChain execute(String code) {
        if (employees.employmentOf(code).isEmpty()) throw new EmployeeNotFoundException(code);
        return store.chainOf(code);
    }
}
