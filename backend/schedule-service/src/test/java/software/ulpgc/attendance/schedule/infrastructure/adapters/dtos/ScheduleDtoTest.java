package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleDtoTest {
    private final TimeSlot morning = new TimeSlot(LocalTime.of(8, 0), Duration.ofHours(5));
    private final TimeSlot afternoon = new TimeSlot(LocalTime.of(15, 0), Duration.ofHours(3));
    private final LocalDate start = LocalDate.of(2026, 1, 5);

    @Test
    void should_round_trip_continuous_schedule() {
        assertRoundTrip(new ContinuousSchedule("Office", EnumSet.of(MONDAY, FRIDAY), morning));
    }

    @Test
    void should_round_trip_split_schedule() {
        assertRoundTrip(new SplitSchedule("Shop", EnumSet.of(TUESDAY), morning, afternoon));
    }

    @Test
    void should_round_trip_rotating_schedule_with_free_days() {
        assertRoundTrip(new RotatingSchedule("Factory", start, List.of(Optional.of(new Shift("Morning", morning)), Optional.empty())));
    }

    @Test
    void should_round_trip_on_call_schedule() {
        assertRoundTrip(new OnCallSchedule("Doctor", new Cycle(start, 4), morning));
    }

    @Test
    void should_tag_type_and_keep_id() {
        ScheduleDto dto = ScheduleDto.from("42", new OnCallSchedule("Doctor", new Cycle(start, 4), morning));
        assertEquals("on-call", dto.type());
        assertEquals("42", dto.id());
    }

    @Test
    void should_write_days_in_week_order() {
        assertEquals(List.of("MONDAY", "FRIDAY"), ScheduleDto.from(null, new ContinuousSchedule("Office", EnumSet.of(FRIDAY, MONDAY), morning)).days());
    }

    @Test
    void should_write_free_days_as_null() {
        ScheduleDto dto = ScheduleDto.from(null, new RotatingSchedule("Factory", start, List.of(Optional.empty())));
        assertNull(dto.rotation().getFirst());
    }

    @Test
    void should_reject_unknown_type() {
        ScheduleDto dto = new ScheduleDto(null, "weekly", "X", null, null, null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, dto::toSchedule);
    }

    private void assertRoundTrip(Schedule schedule) {
        assertEquals(schedule, ScheduleDto.from("1", schedule).toSchedule());
    }
}
