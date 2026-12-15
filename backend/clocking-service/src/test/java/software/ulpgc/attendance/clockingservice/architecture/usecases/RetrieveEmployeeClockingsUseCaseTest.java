package software.ulpgc.attendance.clockingservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class RetrieveEmployeeClockingsUseCaseTest {
    private static final LocalDateTime MONDAY = LocalDateTime.of(2026, 1, 5, 0, 0);
    private static final LocalDateTime TUESDAY = MONDAY.plusDays(1);
    private final InMemoryClockingStore store = new InMemoryClockingStore();
    private final RetrieveEmployeeClockingsUseCase useCase = new RetrieveEmployeeClockingsUseCase(store, new FakeEmployeeGateway());

    private void save(String id, String employee, LocalDateTime time, ClockingType type) {
        store.save(id, new Clocking(employee, time, type, TERMINAL));
    }

    @Test
    void retrievesTheClockingsOfTheEmployeeInThePeriodSortedByTime() {
        save("exit", "E-001", MONDAY.withHour(15), OUT);
        save("entry", "E-001", MONDAY.withHour(8), IN);
        save("other", "E-002", MONDAY.withHour(8), IN);
        save("next-day", "E-001", TUESDAY.withHour(8), IN);
        assertEquals(List.of("entry", "exit"), List.copyOf(useCase.execute("e-001", MONDAY, TUESDAY).keySet()));
    }

    @Test
    void isEmptyForAnEmployeeWithoutClockings() {
        assertTrue(useCase.execute("E-003", MONDAY, TUESDAY).isEmpty());
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999", MONDAY, TUESDAY));
    }

    @Test
    void periodMustEndAfterItStarts() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", TUESDAY, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", MONDAY, MONDAY));
    }
}
