package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpanishTimeTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 21, 8, 5, 40);

    @Test
    void writesTheDayInSpanish() {
        assertEquals("Lunes, 21 de diciembre", SpanishTime.day(TIME));
    }

    @Test
    void writesHoursAndMinutes() {
        assertEquals("08:05", SpanishTime.time(TIME));
    }

    @Test
    void writesTheElapsedTime() {
        assertEquals("3 h 04", SpanishTime.elapsed(Duration.ofMinutes(184)));
        assertEquals("12 min", SpanishTime.elapsed(Duration.ofMinutes(12)));
    }
}
