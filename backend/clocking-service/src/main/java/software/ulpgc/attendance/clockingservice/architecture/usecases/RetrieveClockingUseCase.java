package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

public class RetrieveClockingUseCase {
    private final ClockingStore store;

    public RetrieveClockingUseCase(ClockingStore store) {
        this.store = store;
    }

    public Clocking execute(String id) {
        return store.load(id).orElseThrow(() -> new ClockingNotFoundException(id));
    }
}
