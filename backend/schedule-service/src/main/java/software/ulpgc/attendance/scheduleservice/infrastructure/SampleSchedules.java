package software.ulpgc.attendance.scheduleservice.infrastructure;

import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.CreateScheduleUseCase;

import java.time.LocalDate;
import java.util.List;

import static java.time.DayOfWeek.*;
import static java.time.Duration.ofHours;
import static software.ulpgc.attendance.scheduleservice.architecture.model.Schedules.*;

public class SampleSchedules {
    private static final LocalDate FIRST_MONDAY = LocalDate.of(2026, 1, 5);
    private static final List<Schedule> SAMPLES = List.of(
            continuous("Office").between(MONDAY, FRIDAY).at(8, 0).lasting(ofHours(7)),
            split("Restaurant").between(TUESDAY, SUNDAY)
                    .at(12, 0).lasting(ofHours(4))
                    .andAt(20, 0).lasting(ofHours(4)),
            rotating("Ward").from(FIRST_MONDAY)
                    .shift("Morning").at(7, 0).lasting(ofHours(8))
                    .shift("Afternoon").at(15, 0).lasting(ofHours(8))
                    .shift("Night").at(23, 0).lasting(ofHours(8))
                    .dayOff()
                    .repeat(),
            onCall("Emergency").from(FIRST_MONDAY).every(4).at(8, 0).lasting(ofHours(24)));

    public void addTo(ScheduleStore store) {
        if (!store.all().isEmpty()) return;
        CreateScheduleUseCase useCase = new CreateScheduleUseCase(store);
        SAMPLES.forEach(useCase::execute);
    }
}
