package software.ulpgc.attendance.assignmentservice.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssigneeTest {
    @Test
    void employeeCodeIsStripped() {
        assertEquals("E-001", new Employee(" E-001 ").code());
    }

    @Test
    void departmentNameIsStripped() {
        assertEquals("Kitchen", new Department(" Kitchen ").name());
    }

    @Test
    void employeeNeedsACode() {
        assertThrows(IllegalArgumentException.class, () -> new Employee(null));
        assertThrows(IllegalArgumentException.class, () -> new Employee(" "));
    }

    @Test
    void departmentNeedsAName() {
        assertThrows(IllegalArgumentException.class, () -> new Department(null));
        assertThrows(IllegalArgumentException.class, () -> new Department(" "));
    }

    @Test
    void sameEmployeeIgnoringCase() {
        assertTrue(new Employee("e-001").sameAs(new Employee("E-001")));
        assertFalse(new Employee("E-001").sameAs(new Employee("E-002")));
    }

    @Test
    void sameDepartmentIgnoringCase() {
        assertTrue(new Department("kitchen").sameAs(new Department("Kitchen")));
        assertFalse(new Department("Kitchen").sameAs(new Department("Nursing")));
    }

    @Test
    void anEmployeeIsNeverADepartmentWithTheSameName() {
        assertFalse(new Employee("Kitchen").sameAs(new Department("Kitchen")));
        assertFalse(new Department("Kitchen").sameAs(new Employee("Kitchen")));
    }
}
