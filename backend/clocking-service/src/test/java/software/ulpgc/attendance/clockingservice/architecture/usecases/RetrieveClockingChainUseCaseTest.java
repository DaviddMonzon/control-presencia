package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class RetrieveClockingChainUseCaseTest {
    private static final LocalDateTime MONDAY_8 = LocalDateTime.of(2026, 1, 5, 8, 0);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RetrieveClockingChainUseCase useCase = new RetrieveClockingChainUseCase(store, new FakeEmployeeGateway());

    @Test
    void retrievesTheChainOfTheEmployeeInRegistrationOrder() {
        store.save("entry", Clocking.in("E-001", MONDAY_8, TERMINAL));
        store.save("other", Clocking.in("E-002", MONDAY_8, TERMINAL));
        store.save("exit", Clocking.out("E-001", MONDAY_8.plusHours(7), TERMINAL));
        ClockingChain chain = useCase.execute("e-001");
        assertEquals(List.of("entry", "exit"), chain.links().stream().map(SealedClocking::id).toList());
        assertTrue(chain.isIntact());
    }

    @Test
    void isEmptyForAnEmployeeWithoutClockings() {
        assertEquals(0, useCase.execute("E-003").size());
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999"));
    }
}
