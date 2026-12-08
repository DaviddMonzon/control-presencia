package software.ulpgc.attendance.employeeservice.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleEmployeesTest {
    @Test
    void addsActiveAndTerminatedEmployeesToAnEmptyStore() {
        InMemoryEmployeeStore store = new InMemoryEmployeeStore();
        new SampleEmployees().addTo(store);
        assertTrue(store.all().stream().anyMatch(employee -> employee.leftOn().isEmpty()));
        assertTrue(store.all().stream().anyMatch(employee -> employee.leftOn().isPresent()));
    }

    @Test
    void doesNotTouchAStoreWithEmployees() {
        InMemoryEmployeeStore store = new InMemoryEmployeeStore();
        Employee mine = new Employee("X-1", "Test", "User", "Hall", LocalDate.of(2026, 1, 1), Optional.empty());
        store.save(mine);
        new SampleEmployees().addTo(store);
        assertEquals(List.of(mine), store.all());
    }
}
