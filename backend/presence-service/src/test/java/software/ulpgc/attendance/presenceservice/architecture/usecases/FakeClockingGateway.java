package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.ports.ClockingGateway;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

record FakeClockingGateway(Map<String, List<Clocking>> clockings) implements ClockingGateway {
    @Override
    public List<Clocking> clockingsBetween(String code, LocalDateTime from, LocalDateTime to) {
        return clockings.getOrDefault(code, List.of()).stream()
                .filter(clocking -> !clocking.time().isBefore(from) && clocking.time().isBefore(to)).toList();
    }
}
