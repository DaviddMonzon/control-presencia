package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.junit.jupiter.api.Assertions.*;

class JsonScheduleSerializerTest {
    private final JsonScheduleSerializer serializer = new JsonScheduleSerializer();
    private final TimeSlot slot = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(7));

    @Test
    void writesAContinuousScheduleInTheAgreedFormat() {
        assertEquals("{\"type\":\"continuous\",\"name\":\"Office\",\"days\":[\"MONDAY\"],\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"}}",
                serializer.serialize(new ContinuousSchedule("Office", EnumSet.of(MONDAY), slot)));
    }

    @Test
    void readsWhatItWrites() {
        Schedule schedule = new OnCallSchedule("Doctor", new Cycle(LocalDate.of(2026, 1, 5), 4), slot);
        assertEquals(schedule, serializer.deserialize(serializer.serialize(schedule)));
    }

    @Test
    void rejectsAnUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize("{\"type\":\"weekly\",\"name\":\"X\"}"));
    }

    @Test
    void writesASplitScheduleInTheAgreedFormat() {
        TimeSlot afternoon = new TimeSlot(LocalTime.of(17, 0), Duration.ofHours(4));
        assertEquals("{\"type\":\"split\",\"name\":\"Shop\",\"days\":[\"MONDAY\",\"FRIDAY\"],\"morning\":{\"start\":\"08:00\",\"length\":\"PT7H\"},\"afternoon\":{\"start\":\"17:00\",\"length\":\"PT4H\"}}",
                serializer.serialize(new SplitSchedule("Shop", EnumSet.of(MONDAY, FRIDAY), slot, afternoon)));
    }

    @Test
    void writesARotatingScheduleInTheAgreedFormat() {
        assertEquals("{\"type\":\"rotating\",\"name\":\"Ward\",\"start\":\"2026-01-05\",\"rotation\":[{\"name\":\"Morning\",\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"}},null]}",
                serializer.serialize(new RotatingSchedule("Ward", LocalDate.of(2026, 1, 5), List.of(Optional.of(new Shift("Morning", slot)), Optional.empty()))));
    }

    @Test
    void writesAnOnCallScheduleInTheAgreedFormat() {
        assertEquals("{\"type\":\"on-call\",\"name\":\"Emergency\",\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"},\"cycle\":{\"start\":\"2026-01-05\",\"length\":4}}",
                serializer.serialize(new OnCallSchedule("Emergency", new Cycle(LocalDate.of(2026, 1, 5), 4), slot)));
    }
}
