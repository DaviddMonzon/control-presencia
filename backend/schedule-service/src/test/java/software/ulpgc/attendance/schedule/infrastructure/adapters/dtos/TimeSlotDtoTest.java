package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeSlotDtoTest {
    @Test
    void should_use_iso_8601_text() {
        assertEquals(new TimeSlotDto("08:00", "PT7H"), TimeSlotDto.from(new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7))));
    }

    @Test
    void should_convert_back_to_time_slot() {
        assertEquals(new TimeSlot(LocalTime.of(22, 30), Duration.ofMinutes(510)), new TimeSlotDto("22:30", "PT8H30M").toTimeSlot());
    }

    @Test
    void should_reject_invalid_length() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlotDto("08:00", "PT25H").toTimeSlot());
    }
}
