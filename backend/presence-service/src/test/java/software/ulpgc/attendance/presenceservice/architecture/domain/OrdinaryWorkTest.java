package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrdinaryWorkTest {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final WorkedPeriod MORNING = new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusHours(4)));
    private static final WorkedPeriod AFTERNOON = new WorkedPeriod(EIGHT.plusHours(5), Optional.of(EIGHT.plusHours(8)));

    @Test
    void needsItsPeriods() {
        assertThrows(IllegalArgumentException.class, () -> new OrdinaryWork(null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new OrdinaryWork(List.of(), null));
    }

    @Test
    void addsUpItsClosedPeriodsInOrder() {
        OrdinaryWork work = new OrdinaryWork(List.of(), List.of(AFTERNOON, MORNING));
        assertEquals(List.of(MORNING, AFTERNOON), work.periods());
        assertEquals(Duration.ofHours(7), work.total());
        assertEquals(Optional.of(EIGHT.plusHours(8)), work.lastExit());
    }

    @Test
    void leavesOutPeriodsWithoutExit() {
        OrdinaryWork work = new OrdinaryWork(List.of(), List.of(MORNING, new WorkedPeriod(EIGHT.plusHours(5), Optional.empty())));
        assertEquals(List.of(MORNING), work.periods());
        assertEquals(Optional.of(EIGHT.plusHours(4)), work.lastExit());
    }

    @Test
    void leavesOutWorkDuringAGuard() {
        ScheduledPeriod guard = new ScheduledPeriod(EIGHT.plusHours(5), EIGHT.plusHours(29), true);
        OrdinaryWork work = new OrdinaryWork(List.of(guard), List.of(MORNING, AFTERNOON));
        assertEquals(List.of(MORNING), work.periods());
    }

    @Test
    void keepsWorkDuringARegularPeriod() {
        ScheduledPeriod regular = new ScheduledPeriod(EIGHT.plusHours(5), EIGHT.plusHours(8));
        assertEquals(Duration.ofHours(7), new OrdinaryWork(List.of(regular), List.of(MORNING, AFTERNOON)).total());
    }

    @Test
    void noWorkHasNoTimeNorExit() {
        OrdinaryWork work = new OrdinaryWork(List.of(), List.of());
        assertEquals(Duration.ZERO, work.total());
        assertEquals(Optional.empty(), work.lastExit());
    }
}
