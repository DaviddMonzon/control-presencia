package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.WEB;

class RetrieveClockingUseCaseTest {
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RetrieveClockingUseCase useCase = new RetrieveClockingUseCase(store);

    @Test
    void retrievesAStoredClocking() {
        Clocking entry = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), WEB);
        store.save("c-1", entry);
        assertEquals(entry, useCase.execute("c-1"));
    }

    @Test
    void unknownClockingIsNotFound() {
        assertThrows(ClockingNotFoundException.class, () -> useCase.execute("unknown"));
    }
}
