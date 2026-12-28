package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ClockingType;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.model.RegisteredClocking;
import software.ulpgc.attendance.clockingapp.architecture.usecases.FakeBackend;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfirmationPageTest {
    private static ConfirmationPage pageOf(ClockingType type, Optional<PresenceStatus> status) {
        return ConfirmationPage.of(new RegisteredClocking(FakeBackend.ANA, new Clocking(LocalDateTime.of(2026, 12, 21, 8, 12), type), status));
    }

    @Test
    void lateEntryIsConfirmedAsWrong() {
        ConfirmationPage page = pageOf(ClockingType.IN, Optional.of(PresenceStatus.LATE));
        assertEquals("Entrada registrada a las 08:12", page.message());
        assertEquals("Retraso", page.status());
        assertTrue(page.wrong());
    }

    @Test
    void exitIsConfirmed() {
        ConfirmationPage page = pageOf(ClockingType.OUT, Optional.of(PresenceStatus.PRESENT));
        assertEquals("Salida registrada a las 08:12", page.message());
        assertEquals("Fuera", page.status());
        assertFalse(page.wrong());
    }

    @Test
    void clockingOutsideTheScheduleIsNotShownAsAbsent() {
        assertEquals("Fuera de horario", pageOf(ClockingType.IN, Optional.of(PresenceStatus.ABSENT)).status());
        assertEquals("Fuera de horario", pageOf(ClockingType.OUT, Optional.of(PresenceStatus.DAY_OFF)).status());
    }

    @Test
    void unknownStatusIsLeftOut() {
        assertEquals("", pageOf(ClockingType.IN, Optional.empty()).status());
    }
}
