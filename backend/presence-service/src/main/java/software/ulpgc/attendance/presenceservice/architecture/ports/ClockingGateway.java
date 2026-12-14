package software.ulpgc.attendance.presenceservice.architecture.ports;

import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;

import java.time.LocalDateTime;
import java.util.List;

public interface ClockingGateway {
    List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to);
}
