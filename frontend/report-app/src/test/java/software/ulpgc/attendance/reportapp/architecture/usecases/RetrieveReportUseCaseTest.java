package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeReport;
import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrieveReportUseCaseTest {
    private static final Period PERIOD = new Period(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 17));
    private final FakeBackend backend = new FakeBackend();
    private final RetrieveReportUseCase useCase = new RetrieveReportUseCase(backend, backend);

    @Test
    void joinsTheEmployeeAndTheReport() {
        assertEquals(new EmployeeReport(FakeBackend.ANA, backend.reportOf("0101", PERIOD)), useCase.execute("0101", PERIOD));
    }

    @Test
    void unknownEmployeeIsReported() {
        assertThrows(EmployeeNotFoundException.class, () -> useCase.execute("0499", PERIOD));
    }
}
