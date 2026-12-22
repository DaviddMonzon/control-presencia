package software.ulpgc.attendance.clockingapp.architecture.model;

import java.util.Optional;

public record RegisteredClocking(Employee employee, Clocking clocking, Optional<PresenceStatus> status) {
}
