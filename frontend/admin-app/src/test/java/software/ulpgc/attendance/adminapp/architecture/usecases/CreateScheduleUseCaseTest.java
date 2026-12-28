package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;

import java.time.DayOfWeek;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateScheduleUseCaseTest {
    private final FakeBackend backend = new FakeBackend();
    private final Schedule weekend = new ContinuousSchedule("Fin de semana", Set.of(DayOfWeek.SATURDAY), FakeBackend.MORNING);

    @Test
    void createsTheSchedule() {
        new CreateScheduleUseCase(backend.scheduleGateway()).execute(weekend);
        assertEquals(weekend, backend.schedules.getLast().schedule());
    }

    @Test
    void refusalOfTheBackendIsNotHidden() {
        backend.refusal = Optional.of(Refusal.SCHEDULE_NAME_TAKEN);
        assertThrows(RefusedException.class, () -> new CreateScheduleUseCase(backend.scheduleGateway()).execute(weekend));
        assertEquals(1, backend.schedules.size());
    }
}
