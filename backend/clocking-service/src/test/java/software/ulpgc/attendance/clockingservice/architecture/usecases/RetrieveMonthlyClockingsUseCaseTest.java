package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class RetrieveMonthlyClockingsUseCaseTest {
    private static final YearMonth JANUARY = YearMonth.of(2026, 1);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RetrieveMonthlyClockingsUseCase useCase = new RetrieveMonthlyClockingsUseCase(store, new FakeEmployeeGateway());

    private List<String> idsOf(List<SealedClocking> clockings) {
        return clockings.stream().map(SealedClocking::id).toList();
    }

    @Test
    void retrievesTheClockingsOfTheMonthFromItsFirstToItsLastSecond() {
        store.save("december", Clocking.in("E-001", LocalDateTime.of(2025, 12, 31, 22, 0), TERMINAL));
        store.save("first", Clocking.out("E-001", LocalDateTime.of(2026, 1, 1, 0, 0), TERMINAL));
        store.save("last", Clocking.in("E-001", LocalDateTime.of(2026, 1, 31, 23, 59, 59), TERMINAL));
        store.save("february", Clocking.out("E-001", LocalDateTime.of(2026, 2, 1, 0, 0), TERMINAL));
        store.save("other", Clocking.in("E-002", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL));
        assertEquals(List.of("first", "last"), idsOf(useCase.execute("e-001", JANUARY)));
    }

    @Test
    void firstClockingOfTheMonthIsLinkedToTheLastOneOfThePreviousMonth() {
        store.save("december", Clocking.in("E-001", LocalDateTime.of(2025, 12, 31, 22, 0), TERMINAL));
        store.save("january", Clocking.out("E-001", LocalDateTime.of(2026, 1, 1, 6, 0), TERMINAL));
        SealedClocking december = useCase.execute("E-001", YearMonth.of(2025, 12)).getFirst();
        assertEquals(december.seal(), useCase.execute("E-001", JANUARY).getFirst().previous());
    }

    @Test
    void isEmptyForAMonthWithoutClockings() {
        assertTrue(useCase.execute("E-001", JANUARY).isEmpty());
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999", JANUARY));
    }
}
