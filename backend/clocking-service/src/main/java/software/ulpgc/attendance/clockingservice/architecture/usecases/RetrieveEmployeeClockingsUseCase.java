package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.time.LocalDateTime;
import java.util.Map;

public class RetrieveEmployeeClockingsUseCase {
    private final ClockingStore store;

    public RetrieveEmployeeClockingsUseCase(ClockingStore store) {
        this.store = store;
    }

    public Map<String, Clocking> execute(String code, LocalDateTime from, LocalDateTime to) {
        if (!to.isAfter(from)) throw new IllegalArgumentException("Period ends before it starts: " + from + " - " + to);
        return store.of(code, from, to);
    }
}
