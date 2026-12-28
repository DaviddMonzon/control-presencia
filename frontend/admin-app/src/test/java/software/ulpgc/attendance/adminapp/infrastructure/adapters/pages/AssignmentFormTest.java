package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AssignmentFormTest {
    private static final LocalDate START = LocalDate.of(2027, 1, 1);

    @Test
    void personIsReadFromTheSuggestion() {
        AssignmentForm form = new AssignmentForm(false, "Ana Suárez · 0101", "", "s1", "2027-01-01", "");
        assertEquals(Map.of(), form.validate());
        assertEquals(new Assignment(new Assignee.Person("0101"), "s1", START, Optional.empty()), form.toAssignment());
    }

    @Test
    void personCanBeWrittenByName() {
        Employee namesake = new Employee("0109", "Ana", "Suárez", "Planta", START, Optional.empty());
        Form written = new Form(Map.of("person", List.of("ana suarez")));
        assertEquals("0101", AssignmentForm.of(written, List.of(FakeBackend.ANA, FakeBackend.IVAN)).code());
        assertEquals("ana suarez", AssignmentForm.of(written, List.of(FakeBackend.ANA, namesake)).code());
    }

    @Test
    void departmentCanHaveAnEnd() {
        assertEquals(new Assignment(new Assignee.Department("Oficina"), "s1", START, Optional.of(START.plusDays(1))),
                new AssignmentForm(true, "", "Oficina", "s1", "2027-01-01", "2027-01-02").toAssignment());
    }

    @Test
    void explainsWhatIsMissing() {
        assertEquals(Map.of("assignee", "Elige una persona.", "schedule", "Elige un horario.", "dates", "Falta la fecha de inicio."), new AssignmentForm(false, "", "", "", "", "").validate());
        assertEquals("Elige un departamento.", new AssignmentForm(true, "0101", "", "s1", "2027-01-01", "").validate().get("assignee"));
    }

    @Test
    void endBeforeStartIsExplained() {
        assertEquals(Map.of("dates", "La fecha final es anterior a la inicial."), new AssignmentForm(true, "", "Oficina", "s1", "2027-01-02", "2027-01-01").validate());
    }
}
