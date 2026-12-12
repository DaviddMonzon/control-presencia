package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

public class FutureClockingException extends RuntimeException {
    public FutureClockingException(Clocking clocking) {
        super("Clocking in the future: " + clocking.time());
    }
}
