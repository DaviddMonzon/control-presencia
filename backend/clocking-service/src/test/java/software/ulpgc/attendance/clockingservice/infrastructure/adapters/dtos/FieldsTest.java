package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingType;

import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.*;

class FieldsTest {
    @Test
    void returnsAPresentValue() {
        assertEquals("E-001", required("E-001", "employee"));
    }

    @Test
    void namesTheMissingField() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> required(null, "employee"));
        assertEquals("Missing employee", exception.getMessage());
    }

    @Test
    void parsesAnIsoDateTime() {
        assertEquals(LocalDateTime.of(2026, 1, 5, 8, 0), dateTime("2026-01-05T08:00", "time"));
    }

    @Test
    void namesTheMissingOrInvalidDateTime() {
        assertEquals("Missing time", assertThrows(IllegalArgumentException.class, () -> dateTime(null, "time")).getMessage());
        assertEquals("Invalid time: 05/01/2026 08:00",
                assertThrows(IllegalArgumentException.class, () -> dateTime("05/01/2026 08:00", "time")).getMessage());
    }

    @Test
    void parsesAnIsoMonth() {
        assertEquals(YearMonth.of(2026, 1), month("2026-01", "month"));
    }

    @Test
    void namesTheMissingOrInvalidMonth() {
        assertEquals("Missing month", assertThrows(IllegalArgumentException.class, () -> month(null, "month")).getMessage());
        assertEquals("Invalid month: 2026-13", assertThrows(IllegalArgumentException.class, () -> month("2026-13", "month")).getMessage());
        assertEquals("Invalid month: 01-2026", assertThrows(IllegalArgumentException.class, () -> month("01-2026", "month")).getMessage());
    }

    @Test
    void readsAConstantIgnoringCaseAndSpaces() {
        assertEquals(ClockingType.OUT, oneOf(ClockingType.class, " out ", "type"));
    }

    @Test
    void namesTheMissingOrUnknownConstant() {
        assertEquals("Missing type", assertThrows(IllegalArgumentException.class,
                () -> oneOf(ClockingType.class, null, "type")).getMessage());
        assertEquals("Invalid type: BREAK", assertThrows(IllegalArgumentException.class,
                () -> oneOf(ClockingType.class, "BREAK", "type")).getMessage());
    }
}
