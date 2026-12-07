package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.Cycle;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CycleDtoTest {
    private final Cycle cycle = new Cycle(LocalDate.of(2026, 1, 5), 7);

    @Test
    void should_use_iso_8601_date() {
        assertEquals(new CycleDto("2026-01-05", 7), CycleDto.from(cycle));
    }

    @Test
    void should_convert_back_to_cycle() {
        assertEquals(cycle, CycleDto.from(cycle).toCycle());
    }
}
