package software.ulpgc.attendance.reportapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeFilterTest {
    private static final Employee ANA = new Employee("0101", "Ana", "Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty());

    @Test
    void emptyFilterAcceptsEverybody() {
        assertTrue(new EmployeeFilter("", "").accepts(ANA));
    }

    @Test
    void searchesByNameWithoutAccentsOrCase() {
        assertTrue(new EmployeeFilter("ana suarez", "").accepts(ANA));
        assertFalse(new EmployeeFilter("Luis", "").accepts(ANA));
    }

    @Test
    void searchesByCode() {
        assertTrue(new EmployeeFilter("010", "").accepts(ANA));
        assertTrue(new EmployeeFilter("Ana Suárez 0101", "").accepts(ANA));
    }

    @Test
    void filtersByDepartment() {
        assertTrue(new EmployeeFilter("", "Oficina").accepts(ANA));
        assertFalse(new EmployeeFilter("", "Planta").accepts(ANA));
    }
}
