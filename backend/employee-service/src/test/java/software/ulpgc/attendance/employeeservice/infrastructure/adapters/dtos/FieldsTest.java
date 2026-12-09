package software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.Fields.date;
import static software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.Fields.required;

class FieldsTest {
    @Test
    void returnsAPresentValue() {
        assertEquals("E-001", required("E-001", "code"));
    }

    @Test
    void namesTheMissingField() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> required(null, "department"));
        assertEquals("Missing department", exception.getMessage());
    }

    @Test
    void parsesAnIsoDate() {
        assertEquals(LocalDate.of(2026, 12, 31), date("2026-12-31", "date"));
    }

    @Test
    void namesTheMissingOrInvalidDate() {
        assertEquals("Missing hiredOn", assertThrows(IllegalArgumentException.class, () -> date(null, "hiredOn")).getMessage());
        assertEquals("Invalid date: 31/12/2026",
                assertThrows(IllegalArgumentException.class, () -> date("31/12/2026", "date")).getMessage());
    }
}
