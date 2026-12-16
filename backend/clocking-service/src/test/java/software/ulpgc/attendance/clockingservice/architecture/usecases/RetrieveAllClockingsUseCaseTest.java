package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;

class RetrieveAllClockingsUseCaseTest {
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RetrieveAllClockingsUseCase useCase = new RetrieveAllClockingsUseCase(store);

    @Test
    void isEmptyWithoutClockings() {
        assertTrue(useCase.execute().isEmpty());
    }

    @Test
    void retrievesEveryClockingInRegistrationOrder() {
        store.save("c-1", Clocking.in("E-002", LocalDateTime.of(2026, 1, 5, 9, 0), MOBILE));
        store.save("c-2", Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), MOBILE));
        assertEquals(List.of("c-1", "c-2"), List.copyOf(useCase.execute().keySet()));
    }
}
