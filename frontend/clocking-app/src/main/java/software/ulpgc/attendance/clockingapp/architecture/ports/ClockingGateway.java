package software.ulpgc.attendance.clockingapp.architecture.ports;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;

import java.time.LocalDateTime;
import java.util.List;

public interface ClockingGateway {
    List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to);

    void register(String code, Clocking clocking);
}
