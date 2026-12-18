package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;

import java.time.YearMonth;
import java.util.List;

public class RetrieveMonthlyClockingsUseCase {
    private final ClockingStore store;
    private final EmployeeGateway employees;

    public RetrieveMonthlyClockingsUseCase(ClockingStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public List<SealedClocking> execute(String code, YearMonth month) {
        if (employees.employmentOf(code).isEmpty()) throw new EmployeeNotFoundException(code);
        return store.sealedOf(code, month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay());
    }
}
