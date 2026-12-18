package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.usecases.RetrieveAlertsUseCaseTest.alert;

class DeleteAlertUseCaseTest {
    private final InMemoryAlertStore store = new InMemoryAlertStore();
    private final DeleteAlertUseCase useCase = new DeleteAlertUseCase(store);

    @Test
    void attendedAlertIsNoLongerPending() {
        store.save("a", alert("E-001"));
        store.save("b", alert("E-002"));
        useCase.execute("a");
        assertEquals(Set.of("b"), store.all().keySet());
    }

    @Test
    void unknownOrAlreadyAttendedAlertIsNotFound() {
        store.save("a", alert("E-001"));
        useCase.execute("a");
        assertThrows(AlertNotFoundException.class, () -> useCase.execute("a"));
        assertThrows(AlertNotFoundException.class, () -> useCase.execute("x"));
    }
}
