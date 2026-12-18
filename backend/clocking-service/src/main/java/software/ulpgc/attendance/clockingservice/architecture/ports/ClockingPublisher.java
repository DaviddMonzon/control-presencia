package software.ulpgc.attendance.clockingservice.architecture.ports;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

public interface ClockingPublisher {
    void publish(String id, Clocking clocking);
}
