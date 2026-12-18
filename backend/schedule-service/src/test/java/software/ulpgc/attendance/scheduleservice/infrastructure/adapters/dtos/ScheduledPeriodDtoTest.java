package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ScheduledPeriod;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduledPeriodDtoTest {
    @Test
    void keepsItsLabelAndUsesIsoDateTimes() {
        ScheduledPeriod period = new ScheduledPeriod("Night", LocalDateTime.of(2026, 1, 5, 22, 0), LocalDateTime.of(2026, 1, 6, 6, 0));
        assertEquals(new ScheduledPeriodDto("Night", "2026-01-05T22:00", "2026-01-06T06:00", false), ScheduledPeriodDto.from(period));
    }

    @Test
    void marksOnCallPeriods() {
        ScheduledPeriod guard = new ScheduledPeriod("Guard", LocalDateTime.of(2026, 1, 5, 8, 0), LocalDateTime.of(2026, 1, 6, 8, 0)).asOnCall();
        assertEquals(new ScheduledPeriodDto("Guard", "2026-01-05T08:00", "2026-01-06T08:00", true), ScheduledPeriodDto.from(guard));
    }
}
