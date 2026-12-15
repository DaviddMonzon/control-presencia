package software.ulpgc.attendance.scheduleservice.infrastructure;

import software.ulpgc.attendance.scheduleservice.architecture.model.*;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.CreateScheduleUseCase;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static java.time.DayOfWeek.*;

public class SampleSchedules {
    private static final List<Schedule> SAMPLES = List.of(
            new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), slot(8, 7)),
            new SplitSchedule("Restaurant", EnumSet.range(TUESDAY, SUNDAY), slot(12, 4), slot(20, 4)),
            new RotatingSchedule("Ward", LocalDate.of(2026, 1, 5), List.of(
                    Optional.of(new Shift("Morning", slot(7, 8))),
                    Optional.of(new Shift("Afternoon", slot(15, 8))),
                    Optional.of(new Shift("Night", slot(23, 8))),
                    Optional.empty())),
            new OnCallSchedule("Emergency", new Cycle(LocalDate.of(2026, 1, 5), 4), slot(8, 24)));

    public void addTo(ScheduleStore store) {
        if (!store.all().isEmpty()) return;
        CreateScheduleUseCase useCase = new CreateScheduleUseCase(store);
        SAMPLES.forEach(useCase::execute);
    }

    private static TimeSlot slot(int hour, int hours) {
        return new TimeSlot(LocalTime.of(hour, 0), Duration.ofHours(hours));
    }
}
