package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FieldsTest {
    @Test
    void requiredValueIsReturned() {
        assertEquals("E-001", Fields.required("E-001", "code"));
    }

    @Test
    void missingValueIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Fields.required(null, "code"));
        assertThrows(IllegalArgumentException.class, () -> Fields.date(null, "date"));
    }

    @Test
    void readsAnIsoDate() {
        assertEquals(LocalDate.of(2026, 12, 14), Fields.date("2026-12-14", "date"));
    }

    @Test
    void invalidDateIsRejectedNamingTheField() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Fields.date("14/12/2026", "from"));
        assertEquals("Invalid from: 14/12/2026", exception.getMessage());
    }
}
