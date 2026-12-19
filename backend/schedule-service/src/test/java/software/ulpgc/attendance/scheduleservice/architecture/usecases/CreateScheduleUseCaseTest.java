package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateScheduleUseCaseTest {
    private static final Schedule OFFICE = new ContinuousSchedule("Office", EnumSet.range(MONDAY, FRIDAY), TimeSlot.at(8, 0).lasting(Duration.ofHours(7)));

    private final InMemoryScheduleStore store = new InMemoryScheduleStore();
    private final CreateScheduleUseCase useCase = new CreateScheduleUseCase(store);

    @Test
    void storesTheScheduleUnderTheReturnedId() {
        String id = useCase.execute(OFFICE);
        assertEquals(Optional.of(OFFICE), store.load(id));
    }

    @Test
    void returnsAUuid() {
        String id = useCase.execute(OFFICE);
        assertDoesNotThrow(() -> UUID.fromString(id));
    }

    @Test
    void givesEachScheduleADifferentId() {
        Schedule shop = new ContinuousSchedule("Shop", EnumSet.of(SATURDAY), TimeSlot.at(9, 0).lasting(Duration.ofHours(5)));
        assertNotEquals(useCase.execute(OFFICE), useCase.execute(shop));
    }

    @Test
    void rejectsANameAlreadyInUseIgnoringCase() {
        useCase.execute(OFFICE);
        Schedule otherOffice = new ContinuousSchedule("office", EnumSet.of(SATURDAY), TimeSlot.at(9, 0).lasting(Duration.ofHours(5)));
        assertThrows(ScheduleAlreadyExistsException.class, () -> useCase.execute(otherOffice));
        assertEquals(1, store.all().size());
    }
}
