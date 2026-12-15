package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeSlotDtoTest {
    @Test
    void usesIsoText() {
        assertEquals(new TimeSlotDto("08:00", "PT7H"), TimeSlotDto.from(new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7))));
    }

    @Test
    void convertsBackToATimeSlot() {
        assertEquals(new TimeSlot(LocalTime.of(22, 30), Duration.ofMinutes(510)), new TimeSlotDto("22:30", "PT8H30M").toTimeSlot());
    }

    @Test
    void rejectsAnInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlotDto("08:00", "PT25H").toTimeSlot());
    }
}
