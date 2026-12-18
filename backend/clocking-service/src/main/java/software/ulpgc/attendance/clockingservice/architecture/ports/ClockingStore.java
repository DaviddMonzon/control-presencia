package software.ulpgc.attendance.clockingservice.architecture.ports;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClockingStore {
    void save(SealedClocking clocking);

    Optional<Clocking> load(String id);

    Map<String, Clocking> all();

    Optional<SealedClocking> lastOf(String employee);

    Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to);

    List<SealedClocking> sealedOf(String employee, LocalDateTime from, LocalDateTime to);

    ClockingChain chainOf(String employee);
}
