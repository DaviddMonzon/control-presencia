package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;

import java.time.DateTimeException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HolidayDtoTest {
    private final Holiday christmas = new Holiday(LocalDate.of(2026, 12, 25), "Christmas");

    @Test
    void convertsInBothDirections() {
        assertEquals(new HolidayDto("2026-12-25", "Christmas"), HolidayDto.from(christmas));
        assertEquals(christmas, HolidayDto.from(christmas).toHoliday());
    }

    @Test
    void rejectsAMissingOrInvalidDate() {
        assertThrows(IllegalArgumentException.class, () -> new HolidayDto(null, "Christmas").toHoliday());
        assertThrows(DateTimeException.class, () -> new HolidayDto("2026-02-30", "Christmas").toHoliday());
    }
}
