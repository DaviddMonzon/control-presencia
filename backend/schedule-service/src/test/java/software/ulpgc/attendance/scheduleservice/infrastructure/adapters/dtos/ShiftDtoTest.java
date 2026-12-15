package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.Shift;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShiftDtoTest {
    private final Shift night = new Shift("Night", new TimeSlot(LocalTime.of(22, 0), Duration.ofHours(8)));

    @Test
    void keepsItsNameAndSlot() {
        assertEquals(new ShiftDto("Night", new TimeSlotDto("22:00", "PT8H")), ShiftDto.from(night));
    }

    @Test
    void convertsBackToAShift() {
        assertEquals(night, ShiftDto.from(night).toShift());
    }
}
