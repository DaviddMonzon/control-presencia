package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.Shift;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShiftDtoTest {
    private final Shift night = new Shift("Night", new TimeSlot(LocalTime.of(22, 0), Duration.ofHours(8)));

    @Test
    void should_keep_name_and_slot() {
        assertEquals(new ShiftDto("Night", new TimeSlotDto("22:00", "PT8H")), ShiftDto.from(night));
    }

    @Test
    void should_convert_back_to_shift() {
        assertEquals(night, ShiftDto.from(night).toShift());
    }
}
