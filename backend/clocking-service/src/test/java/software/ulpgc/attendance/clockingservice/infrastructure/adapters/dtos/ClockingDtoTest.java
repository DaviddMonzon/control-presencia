package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.WEB;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.IN;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class ClockingDtoTest {
    private final Clocking entry = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), IN, TERMINAL);
    private final Clocking exit = new Clocking("E-001", LocalDateTime.of(2026, 1, 5, 15, 30, 15), OUT, WEB);

    @Test
    void writesAClocking() {
        assertEquals(new ClockingDto("1", "E-001", "2026-01-05T08:00", "IN", "TERMINAL"), ClockingDto.from("1", entry));
    }

    @Test
    void writesAClockingFromItsEntry() {
        assertEquals(ClockingDto.from("1", entry), ClockingDto.from(Map.entry("1", entry)));
    }

    @Test
    void writesTheJsonOfTheContract() {
        assertEquals("{\"id\":\"2\",\"employee\":\"E-001\",\"time\":\"2026-01-05T15:30:15\",\"type\":\"OUT\",\"origin\":\"WEB\"}",
                new Gson().toJson(ClockingDto.from("2", exit)));
    }

    @Test
    void writesAllClockingsInOrder() {
        Map<String, Clocking> clockings = new LinkedHashMap<>();
        clockings.put("2", exit);
        clockings.put("1", entry);
        assertEquals(List.of(ClockingDto.from("2", exit), ClockingDto.from("1", entry)), ClockingDto.allFrom(clockings));
    }

    @Test
    void readsAClockingWithoutId() {
        assertEquals(entry, new ClockingDto(null, "E-001", "2026-01-05T08:00", "in", "terminal").toClocking());
    }

    @Test
    void rejectsMissingOrInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, null, "2026-01-05T08:00", "IN", "WEB").toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", null, "IN", "WEB").toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", "2026-01-05", "IN", "WEB").toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", "2026-01-05T08:00", "BREAK", "WEB").toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", "2026-01-05T08:00", null, "WEB").toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", "2026-01-05T08:00", "IN", null).toClocking());
        assertThrows(IllegalArgumentException.class, () -> new ClockingDto(null, "E-001", "2026-01-05T08:00", "IN", "FAX").toClocking());
    }
}
