package software.ulpgc.attendance.clockingservice.architecture.ports;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.util.Map;
import java.util.Optional;

public interface ClockingStore {
    void save(String id, Clocking clocking);

    Optional<Clocking> load(String id);

    Map<String, Clocking> all();
}
