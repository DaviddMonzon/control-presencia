package software.ulpgc.attendance.adminapp.architecture.usecases;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminateEmploymentUseCaseTest {
    @Test
    void registersTheLastDay() {
        FakeBackend backend = new FakeBackend();
        LocalDate lastDay = LocalDate.of(2026, 12, 31);
        new TerminateEmploymentUseCase(backend.employeeGateway()).execute("0101", lastDay);
        assertEquals(Optional.of(lastDay), backend.employees.getFirst().leftOn());
    }
}
