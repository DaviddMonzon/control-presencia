package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.Fields.date;
import static software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.Fields.required;

class FieldsTest {
    @Test
    void returnsAPresentValue() {
        assertEquals("office", required("office", "scheduleId"));
    }

    @Test
    void namesTheMissingField() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> required(null, "scheduleId"));
        assertEquals("Missing scheduleId", exception.getMessage());
    }

    @Test
    void parsesAnIsoDate() {
        assertEquals(LocalDate.of(2026, 12, 31), date("2026-12-31", "start"));
    }

    @Test
    void namesTheMissingOrInvalidDate() {
        assertEquals("Missing start", assertThrows(IllegalArgumentException.class, () -> date(null, "start")).getMessage());
        assertEquals("Invalid end: 31/12/2026",
                assertThrows(IllegalArgumentException.class, () -> date("31/12/2026", "end")).getMessage());
    }
}
