package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static java.time.Duration.ofHours;
import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.scheduleservice.architecture.model.Schedules.rotating;

class RotationStepTest {
    private static final LocalDate FIRST_MONDAY = LocalDate.of(2026, 1, 5);
    private final RotationStep start = rotating("Ward").from(FIRST_MONDAY);

    @Test
    void addsTheDaysInOrder() {
        RotationStep step = start.dayOff().shift("Night").at(23, 0).lasting(ofHours(8));
        assertEquals(List.of(Optional.empty(), Optional.of(new Shift("Night", TimeSlot.at(23, 0).lasting(ofHours(8))))), step.rotation());
    }

    @Test
    void eachStepLeavesThePreviousOneUnchanged() {
        start.dayOff();
        assertTrue(start.rotation().isEmpty());
    }

    @Test
    void aRotationWithoutWorkingDaysIsRejectedWhenRepeated() {
        assertThrows(IllegalArgumentException.class, () -> start.dayOff().repeat());
        assertThrows(IllegalArgumentException.class, start::repeat);
    }
}
