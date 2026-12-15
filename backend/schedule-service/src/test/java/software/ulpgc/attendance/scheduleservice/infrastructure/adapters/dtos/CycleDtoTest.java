package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.Cycle;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CycleDtoTest {
    private final Cycle cycle = new Cycle(LocalDate.of(2026, 1, 5), 7);

    @Test
    void usesAnIsoDate() {
        assertEquals(new CycleDto("2026-01-05", 7), CycleDto.from(cycle));
    }

    @Test
    void convertsBackToACycle() {
        assertEquals(cycle, CycleDto.from(cycle).toCycle());
    }
}
