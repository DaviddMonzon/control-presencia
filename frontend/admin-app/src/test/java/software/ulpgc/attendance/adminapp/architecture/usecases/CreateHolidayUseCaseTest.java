package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateHolidayUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final Holiday christmas = new Holiday(LocalDate.of(2026, 12, 25), "Navidad");

    @Test
    void addsTheHoliday() {
        new CreateHolidayUseCase(backend.scheduleGateway()).execute("s1", christmas);
        assertEquals(List.of(christmas), backend.holidays);
    }

    @Test
    void refusalOfTheBackendIsNotHidden() {
        backend.refusal = Optional.of(Refusal.HOLIDAY_REPEATED);
        assertThrows(RefusedException.class, () -> new CreateHolidayUseCase(backend.scheduleGateway()).execute("s1", christmas));
    }
}
