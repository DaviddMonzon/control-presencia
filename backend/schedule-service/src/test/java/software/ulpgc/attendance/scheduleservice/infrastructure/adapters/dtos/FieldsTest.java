package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

class FieldsTest {
    @Test
    void returnsAPresentValue() {
        assertEquals("08:00", required("08:00", "start"));
    }

    @Test
    void namesTheMissingField() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> required(null, "slot"));
        assertEquals("Missing slot", exception.getMessage());
    }
}
