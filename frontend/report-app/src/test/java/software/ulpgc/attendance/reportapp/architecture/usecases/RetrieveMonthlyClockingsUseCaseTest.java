package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveMonthlyClockingsUseCaseTest {
    @Test
    void retrievesTheRecordOfTheMonth() {
        assertEquals("id,employee\r\n2026-12,0101\r\n", new RetrieveMonthlyClockingsUseCase(new FakeBackend()).execute("0101", YearMonth.of(2026, 12)));
    }
}
