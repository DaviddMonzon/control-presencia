package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.ports.BackendException;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefusalsTest {
    private static Runnable rejectedWith(String error) {
        return () -> {
            throw new RequestRejectedException(error);
        };
    }

    @Test
    void knownErrorIsARefusal() {
        RefusedException exception = assertThrows(RefusedException.class, () -> Refusals.translate(rejectedWith("Schedule already exists: Oficina")));
        assertEquals(Refusal.SCHEDULE_NAME_TAKEN, exception.refusal());
    }

    @Test
    void unknownErrorIsAFailure() {
        assertThrows(BackendException.class, () -> Refusals.translate(rejectedWith("Invalid JSON")));
    }
}
