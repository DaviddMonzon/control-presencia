package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AssignmentsPageTest {
    private static final LocalDate START = LocalDate.of(2026, 1, 5);
    private static final List<Assignment> ASSIGNMENTS = List.of(new Assignment(new Assignee.Department("Oficina"), "s1", START, Optional.empty()),
            new Assignment(new Assignee.Person("0402"), "s1", START.plusDays(1), Optional.of(START.plusDays(9))));

    private static List<String> assignees(Map<String, String> parameters) {
        return AssignmentsPage.of(ASSIGNMENTS, List.of(FakeBackend.ANA, FakeBackend.IVAN), List.of(FakeBackend.OFFICE), AssignmentForm.to("", START), Map.of(), new Query("/assignments", parameters))
                .rows().stream().map(AssignmentRow::assignee).toList();
    }

    @Test
    void latestAssignmentComesFirst() {
        assertEquals(List.of("Iván Medina", "Departamento Oficina"), assignees(Map.of()));
    }

    @Test
    void searchesByPersonCodeOrSchedule() {
        assertEquals(List.of("Iván Medina"), assignees(Map.of("text", "ivan")));
        assertEquals(List.of("Iván Medina"), assignees(Map.of("text", "0402")));
        assertEquals(2, assignees(Map.of("text", "oficina")).size());
    }

    @Test
    void filtersByDepartment() {
        assertEquals(List.of("Iván Medina"), assignees(Map.of("department", "Urgencias")));
    }
}
