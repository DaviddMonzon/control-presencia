package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentDtoTest {
    private static final LocalDate JANUARY_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate JANUARY_31 = LocalDate.of(2026, 1, 31);
    private final Assignment ana = new Assignment(new Employee("E-001"), "office", JANUARY_1, Optional.of(JANUARY_31));
    private final Assignment kitchen = new Assignment(new Department("Kitchen"), "restaurant", JANUARY_1, Optional.empty());

    @Test
    void writesAnEmployeeAssignment() {
        assertEquals(new AssignmentDto("1", "E-001", null, "office", "2026-01-01", "2026-01-31"), AssignmentDto.from("1", ana));
    }

    @Test
    void writesADepartmentAssignmentWithoutEnd() {
        assertEquals(new AssignmentDto("2", null, "Kitchen", "restaurant", "2026-01-01", null), AssignmentDto.from("2", kitchen));
    }

    @Test
    void writesAnAssignmentFromItsEntry() {
        assertEquals(AssignmentDto.from("1", ana), AssignmentDto.from(Map.entry("1", ana)));
    }

    @Test
    void leavesTheMissingFieldsOutOfTheJson() {
        assertEquals("{\"id\":\"2\",\"department\":\"Kitchen\",\"scheduleId\":\"restaurant\",\"start\":\"2026-01-01\"}",
                new Gson().toJson(AssignmentDto.from("2", kitchen)));
    }

    @Test
    void writesAllAssignmentsInOrder() {
        Map<String, Assignment> assignments = new LinkedHashMap<>();
        assignments.put("2", kitchen);
        assignments.put("1", ana);
        assertEquals(List.of(AssignmentDto.from("2", kitchen), AssignmentDto.from("1", ana)), AssignmentDto.allFrom(assignments));
    }

    @Test
    void readsAnEmployeeOrADepartmentAssignment() {
        assertEquals(ana, new AssignmentDto(null, "E-001", null, "office", "2026-01-01", "2026-01-31").toAssignment());
        assertEquals(kitchen, new AssignmentDto(null, null, "Kitchen", "restaurant", "2026-01-01", null).toAssignment());
    }

    @Test
    void blankEndMeansOpenEnded() {
        assertEquals(kitchen, new AssignmentDto(null, null, "Kitchen", "restaurant", "2026-01-01", " ").toAssignment());
    }

    @Test
    void needsExactlyOneAssignee() {
        assertThrows(IllegalArgumentException.class,
                () -> new AssignmentDto(null, "E-001", "Kitchen", "office", "2026-01-01", null).toAssignment());
        assertThrows(IllegalArgumentException.class,
                () -> new AssignmentDto(null, null, null, "office", "2026-01-01", null).toAssignment());
    }

    @Test
    void rejectsMissingOrInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> anaWith(null, "2026-01-01", null).toAssignment());
        assertThrows(IllegalArgumentException.class, () -> anaWith("office", null, null).toAssignment());
        assertThrows(IllegalArgumentException.class, () -> anaWith("office", "01/01/2026", null).toAssignment());
        assertThrows(IllegalArgumentException.class, () -> anaWith("office", "2026-01-01", "x").toAssignment());
    }

    private static AssignmentDto anaWith(String scheduleId, String start, String end) {
        return new AssignmentDto(null, "E-001", null, scheduleId, start, end);
    }
}
