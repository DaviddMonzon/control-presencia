package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.*;

class JsonScheduleSerializerTest {
    private final JsonScheduleSerializer serializer = new JsonScheduleSerializer();
    private final TimeSlot slot = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));

    @Test
    void should_write_agreed_json_format() {
        assertEquals("{\"type\":\"continuous\",\"name\":\"Office\",\"days\":[\"MONDAY\"],\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"}}",
                serializer.serialize(new ContinuousSchedule("Office", EnumSet.of(MONDAY), slot)));
    }

    @Test
    void should_write_free_days_as_null() {
        String json = serializer.serialize(new RotatingSchedule("Factory", LocalDate.of(2026, 1, 5), List.of(Optional.of(new Shift("Morning", slot)), Optional.empty())));
        assertTrue(json.endsWith("\"rotation\":[{\"name\":\"Morning\",\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"}},null]}"));
    }

    @Test
    void should_read_what_it_writes() {
        Schedule schedule = new OnCallSchedule("Doctor", new Cycle(LocalDate.of(2026, 1, 5), 4), slot);
        assertEquals(schedule, serializer.deserialize(serializer.serialize(schedule)));
    }

    @Test
    void should_reject_unknown_type() {
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize("{\"type\":\"weekly\",\"name\":\"X\"}"));
    }
}
