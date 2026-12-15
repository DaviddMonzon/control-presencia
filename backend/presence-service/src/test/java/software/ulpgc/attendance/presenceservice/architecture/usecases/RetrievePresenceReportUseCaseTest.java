package software.ulpgc.attendance.presenceservice.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceReport;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCaseTest.*;

class RetrievePresenceReportUseCaseTest {
    private final RetrievePresenceReportUseCase useCase = new RetrievePresenceReportUseCase(RetrievePresenceUseCaseTest.useCase(NEXT_WEEK), NEXT_WEEK);

    @Test
    void coversEachDayOfThePeriodBothIncluded() {
        PresenceReport report = useCase.execute("E-001", MONDAY, MONDAY.plusDays(1));
        assertEquals(2, report.days().size());
        assertEquals(Duration.ofHours(16), report.scheduled());
        assertEquals(Duration.ofMinutes(470), report.worked());
        assertEquals(2, report.incidents().size());
    }

    @Test
    void periodMustNotEndBeforeItStarts() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", MONDAY, MONDAY.minusDays(1)));
    }

    @Test
    void periodCannotBeLongerThanAMonth() {
        assertEquals(31, useCase.execute("E-001", MONDAY.minusDays(30), MONDAY).days().size());
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("E-001", MONDAY.minusDays(31), MONDAY));
    }

    @Test
    void daysWithoutScheduleAreLeftOut() {
        assertTrue(useCase.execute("E-002", MONDAY, MONDAY.plusDays(1)).days().isEmpty());
    }

    @Test
    void unknownEmployeeIsReported() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("E-999", MONDAY, MONDAY));
    }

    @Test
    void periodEndingInTheFutureStopsToday() {
        assertEquals(MONDAY.plusDays(7), useCase.execute("E-001", MONDAY, MONDAY.plusDays(20)).days().getLast().date());
    }

    @Test
    void periodStartingInTheFutureIsRejected() {
        assertThrows(FutureDateException.class, () -> useCase.execute("E-001", MONDAY.plusDays(8), MONDAY.plusDays(9)));
    }
}
