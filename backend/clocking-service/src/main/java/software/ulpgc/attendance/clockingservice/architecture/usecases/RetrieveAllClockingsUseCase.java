package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.util.Map;

public class RetrieveAllClockingsUseCase {
    private final ClockingStore store;

    public RetrieveAllClockingsUseCase(ClockingStore store) {
        this.store = store;
    }

    public Map<String, Clocking> execute() {
        return store.all();
    }
}
