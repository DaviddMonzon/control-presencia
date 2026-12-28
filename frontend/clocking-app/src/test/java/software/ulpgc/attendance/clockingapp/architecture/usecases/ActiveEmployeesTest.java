package software.ulpgc.attendance.clockingapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActiveEmployeesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final FakeBackend backend = new FakeBackend();
    private final ActiveEmployees employees = new ActiveEmployees(backend);

    @Test
    void activeEmployeeIsFound() {
        assertEquals(FakeBackend.ANA, employees.find("0101", TODAY));
    }

    @Test
    void unknownCodeIsReported() {
        assertThrows(EmployeeNotFoundException.class, () -> employees.find("0499", TODAY));
    }

    @Test
    void formerEmployeeCannotClock() {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.of(TODAY.minusDays(2)));
        assertThrows(ClockingNotAllowedException.class, () -> employees.find("0101", TODAY));
    }

    @Test
    void lastDayStillAllowsClocking() {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.of(TODAY));
        assertEquals("0101", employees.find("0101", TODAY).code());
    }

    @Test
    void nightShiftOfTheLastDayCanBeFinishedTheNextMorning() {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.of(TODAY.minusDays(1)));
        assertEquals("0101", employees.find("0101", TODAY).code());
    }

    @Test
    void employeeNotHiredYetCannotClock() {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", TODAY.plusDays(1), Optional.empty());
        assertThrows(ClockingNotAllowedException.class, () -> employees.find("0101", TODAY));
    }
}
