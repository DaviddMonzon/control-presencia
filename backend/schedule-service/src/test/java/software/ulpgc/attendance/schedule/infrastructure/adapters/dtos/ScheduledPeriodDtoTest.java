package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.ScheduledPeriod;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ScheduledPeriodDtoTest {
    @Test
    void should_use_iso_8601_date_times() {
        ScheduledPeriod period = new ScheduledPeriod(LocalDateTime.of(2026, 1, 5, 22, 0), LocalDateTime.of(2026, 1, 6, 6, 0));
        assertEquals(new ScheduledPeriodDto("2026-01-05T22:00", "2026-01-06T06:00"), ScheduledPeriodDto.from(period));
    }
}
