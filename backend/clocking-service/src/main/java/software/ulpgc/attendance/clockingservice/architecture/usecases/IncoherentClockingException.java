package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

public class IncoherentClockingException extends RuntimeException {
    public IncoherentClockingException(Clocking clocking) {
        super("Incoherent clocking: " + clocking.type() + " of " + clocking.employee() + " at " + clocking.time());
    }
}
