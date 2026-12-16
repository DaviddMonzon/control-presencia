package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

import static java.time.Duration.ofHours;
import static org.junit.jupiter.api.Assertions.*;

class LengthStepTest {
    @Test
    void buildsATimeSlotFromItsStartAndLength() {
        assertEquals(new TimeSlot(LocalTime.of(22, 30), Duration.ofMinutes(510)), TimeSlot.at(22, 30).lasting(Duration.ofMinutes(510)));
    }

    @Test
    void passesTheTimeSlotToTheNextStep() {
        assertEquals("08:00 PT7H", new SlotStep<>(slot -> slot.start() + " " + slot.length()).at(8, 0).lasting(ofHours(7)));
    }

    @Test
    void theTimeSlotKeepsItsOwnValidation() {
        assertThrows(IllegalArgumentException.class, () -> TimeSlot.at(8, 0).lasting(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> TimeSlot.at(8, 0).lasting(ofHours(25)));
    }
}
