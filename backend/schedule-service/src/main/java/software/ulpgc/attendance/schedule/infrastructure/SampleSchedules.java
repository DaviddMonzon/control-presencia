package software.ulpgc.attendance.schedule.infrastructure;

import software.ulpgc.attendance.schedule.architecture.model.*;
import software.ulpgc.attendance.schedule.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.schedule.architecture.usecases.CreateScheduleUseCase;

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
            new SplitSchedule("Shop", EnumSet.range(MONDAY, SATURDAY), slot(9, 4), slot(17, 4)),
            new RotatingSchedule("Factory", LocalDate.of(2026, 1, 5), List.of(
                    Optional.of(new Shift("Morning", slot(6, 8))),
                    Optional.of(new Shift("Afternoon", slot(14, 8))),
                    Optional.of(new Shift("Night", slot(22, 8))),
                    Optional.empty())));

    public void addTo(ScheduleStore store) {
        if (!store.all().isEmpty()) return;
        CreateScheduleUseCase useCase = new CreateScheduleUseCase(store);
        SAMPLES.forEach(useCase::execute);
    }

    private static TimeSlot slot(int hour, int hours) {
        return new TimeSlot(LocalTime.of(hour, 0), Duration.ofHours(hours));
    }
}
