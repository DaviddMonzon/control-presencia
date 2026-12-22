package software.ulpgc.attendance.clockingapp.architecture.ports;

import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;

import java.time.LocalDate;

public interface PresenceGateway {
    PresenceStatus statusOf(String code, LocalDate date);
}
