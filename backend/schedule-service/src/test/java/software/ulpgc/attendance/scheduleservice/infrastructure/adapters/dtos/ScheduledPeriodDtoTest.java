package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ScheduledPeriod;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduledPeriodDtoTest {
    @Test
    void keepsItsLabelAndUsesIsoDateTimes() {
        ScheduledPeriod period = new ScheduledPeriod("Night", LocalDateTime.of(2026, 1, 5, 22, 0), LocalDateTime.of(2026, 1, 6, 6, 0));
        assertEquals(new ScheduledPeriodDto("Night", "2026-01-05T22:00", "2026-01-06T06:00"), ScheduledPeriodDto.from(period));
    }
}
