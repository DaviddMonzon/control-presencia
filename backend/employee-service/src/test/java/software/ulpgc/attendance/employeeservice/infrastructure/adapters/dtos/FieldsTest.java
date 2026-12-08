package software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
}
