package software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeDtoTest {
    private final Employee luis = new Employee("E-002", "Luis", "Santana", "Hall",
            LocalDate.of(2025, 9, 15), Optional.of(LocalDate.of(2026, 6, 30)));
    private final EmployeeDto luisDto = new EmployeeDto("E-002", "Luis", "Santana", "Hall", "2025-09-15", "2026-06-30");

    @Test
    void employeeIsConvertedToDto() {
        assertEquals(luisDto, EmployeeDto.from(luis));
    }

    @Test
    void dtoIsConvertedToEmployee() {
        assertEquals(luis, luisDto.toEmployee());
    }

    @Test
    void activeEmployeeHasNoLeavingDateInTheDto() {
        assertNull(EmployeeDto.from(activeLuis()).leftOn());
    }

    @Test
    void missingOrBlankLeavingDateBecomesEmpty() {
        assertEquals(Optional.empty(), dtoLeftOn(null).toEmployee().leftOn());
        assertEquals(Optional.empty(), dtoLeftOn(" ").toEmployee().leftOn());
    }

    @Test
    void missingFieldsAreNamed() {
        assertEquals("Missing code", messageOf(new EmployeeDto(null, "Luis", "Santana", "Hall", "2025-09-15", null)));
        assertEquals("Missing firstName", messageOf(new EmployeeDto("E-002", null, "Santana", "Hall", "2025-09-15", null)));
        assertEquals("Missing lastName", messageOf(new EmployeeDto("E-002", "Luis", null, "Hall", "2025-09-15", null)));
        assertEquals("Missing department", messageOf(new EmployeeDto("E-002", "Luis", "Santana", null, "2025-09-15", null)));
        assertEquals("Missing hiredOn", messageOf(new EmployeeDto("E-002", "Luis", "Santana", "Hall", null, null)));
    }

    @Test
    void invalidDatesAreNamed() {
        assertEquals("Invalid hiredOn: 15/09/2025",
                messageOf(new EmployeeDto("E-002", "Luis", "Santana", "Hall", "15/09/2025", null)));
        assertEquals("Invalid leftOn: tomorrow", messageOf(dtoLeftOn("tomorrow")));
    }

    @Test
    void leavingBeforeBeingHiredIsRejected() {
        assertEquals("Leaving date before hire date: 2025-09-14", messageOf(dtoLeftOn("2025-09-14")));
    }

    private static Employee activeLuis() {
        return new Employee("E-002", "Luis", "Santana", "Hall", LocalDate.of(2025, 9, 15), Optional.empty());
    }

    private static EmployeeDto dtoLeftOn(String leftOn) {
        return new EmployeeDto("E-002", "Luis", "Santana", "Hall", "2025-09-15", leftOn);
    }

    private static String messageOf(EmployeeDto dto) {
        return assertThrows(IllegalArgumentException.class, dto::toEmployee).getMessage();
    }
}
