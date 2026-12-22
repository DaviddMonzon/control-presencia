package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HoursTest {
    @Test
    void writesHoursAndMinutes() {
        assertEquals("91:05", Hours.of(Duration.ofMinutes(5465)));
        assertEquals("—", Hours.of(Duration.ZERO));
    }

    @Test
    void writesTheSignOfADeviation() {
        assertEquals("−0:14", Hours.signed(Duration.ofMinutes(-14)));
        assertEquals("+2:00", Hours.signed(Duration.ofHours(2)));
        assertEquals("0:00", Hours.signed(Duration.ofSeconds(-20)));
    }

    @Test
    void differenceMatchesTheMinutesShown() {
        assertEquals("−0:08", Hours.difference(Duration.parse("PT6H52M43S"), Duration.ofHours(7)));
    }
}
