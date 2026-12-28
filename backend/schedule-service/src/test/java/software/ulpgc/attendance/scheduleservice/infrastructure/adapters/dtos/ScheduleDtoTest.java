package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleDtoTest {
    private final TimeSlot morning = TimeSlot.at(8, 0).lasting(Duration.ofHours(5));
    private final TimeSlot afternoon = TimeSlot.at(15, 0).lasting(Duration.ofHours(3));
    private final LocalDate start = LocalDate.of(2026, 1, 5);

    @Test
    void convertsAContinuousScheduleBothWays() {
        assertRoundTrip(new ContinuousSchedule("Office", EnumSet.of(MONDAY, FRIDAY), morning));
    }

    @Test
    void convertsASplitScheduleBothWays() {
        assertRoundTrip(new SplitSchedule("Shop", EnumSet.of(TUESDAY), morning, afternoon));
    }

    @Test
    void convertsARotatingScheduleWithFreeDaysBothWays() {
        assertRoundTrip(new RotatingSchedule("Factory", start, List.of(Optional.of(new Shift("Morning", morning)), Optional.empty())));
    }

    @Test
    void convertsAnOnCallScheduleBothWays() {
        assertRoundTrip(new OnCallSchedule("Doctor", new Cycle(start, 4), morning));
    }

    @Test
    void tagsItsTypeAndKeepsTheId() {
        ScheduleDto dto = ScheduleDto.from("42", new OnCallSchedule("Doctor", new Cycle(start, 4), morning));
        assertEquals("on-call", dto.type());
        assertEquals("42", dto.id());
    }

    @Test
    void writesTheDaysInWeekOrder() {
        assertEquals(List.of("MONDAY", "FRIDAY"), ScheduleDto.from(null, new ContinuousSchedule("Office", EnumSet.of(FRIDAY, MONDAY), morning)).days());
    }

    @Test
    void writesFreeDaysAsNull() {
        ScheduleDto dto = ScheduleDto.from(null, new RotatingSchedule("Factory", start, List.of(Optional.of(new Shift("Morning", morning)), Optional.empty())));
        assertNull(dto.rotation().get(1));
    }

    @Test
    void rejectsAnUnknownType() {
        ScheduleDto dto = new ScheduleDto(null, "weekly", "X", null, null, null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, dto::toSchedule);
    }

    private void assertRoundTrip(Schedule schedule) {
        assertEquals(schedule, ScheduleDto.from("1", schedule).toSchedule());
    }

    @Test
    void namesAMissingField() {
        ScheduleDto dto = new ScheduleDto(null, "continuous", "Office", List.of("MONDAY"), null, null, null, null, null, null);
        assertEquals("Missing slot", assertThrows(IllegalArgumentException.class, dto::toSchedule).getMessage());
    }

    @Test
    void namesAMissingFieldInsideAnother() {
        ScheduleDto dto = new ScheduleDto(null, "continuous", "Office", List.of("MONDAY"), new TimeSlotDto(null, "PT7H"), null, null, null, null, null);
        assertEquals("Missing start", assertThrows(IllegalArgumentException.class, dto::toSchedule).getMessage());
    }

    @Test
    void readsTheDaysIgnoringCase() {
        assertEquals(EnumSet.of(MONDAY, FRIDAY), ((ContinuousSchedule) officeOn(List.of("monday", "Friday")).toSchedule()).days());
    }

    @Test
    void rejectsAMissingDay() {
        assertThrows(IllegalArgumentException.class, () -> officeOn(Arrays.asList("MONDAY", null)).toSchedule());
    }

    @Test
    void unknownDayIsNamedInTheError() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> officeOn(List.of("LUNES")).toSchedule());
        assertEquals("Invalid day: LUNES", error.getMessage());
    }

    @Test
    void rejectsAnUnknownDay() {
        assertThrows(IllegalArgumentException.class, () -> officeOn(List.of("FUNDAY")).toSchedule());
    }

    private ScheduleDto officeOn(List<String> days) {
        return new ScheduleDto(null, "continuous", "Office", days, TimeSlotDto.from(morning), null, null, null, null, null);
    }
}
