package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RefusalTextTest {
    private final RefusalText text = new RefusalText(List.of(FakeBackend.ANA, FakeBackend.IVAN));

    @Test
    void usesTheNameOfThePerson() {
        assertEquals("Ese código ya es de Ana Suárez.", text.of(Refusal.EMPLOYEE_CODE_TAKEN, "0101"));
        assertEquals("Iván Medina está de baja desde el 30/11/2026.", text.of(Refusal.EMPLOYEE_NOT_ACTIVE, "0402"));
        assertEquals("Iván Medina ya está de baja desde el 30/11/2026.", text.of(Refusal.EMPLOYEE_ALREADY_LEFT, "0402"));
        assertEquals("Ana Suárez no está de alta en esa fecha.", text.of(Refusal.EMPLOYEE_NOT_ACTIVE, "0101"));
    }

    @Test
    void repeatsWhatWasWritten() {
        assertEquals("No se encuentra a «0499». Elige una persona de la lista.", text.of(Refusal.EMPLOYEE_NOT_FOUND, "0499"));
        assertEquals("Ya hay un horario que se llama «Oficina». Elige otro nombre.", text.of(Refusal.SCHEDULE_NAME_TAKEN, "Oficina"));
    }
}
