package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.ActiveAssignments;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HoldersTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final Holders holders = new Holders(List.of(FakeBackend.ANA, FakeBackend.IVAN));

    private static Assignment to(Assignee assignee) {
        return new Assignment(assignee, "s1", TODAY, Optional.empty());
    }

    private static ScheduleUse use(Assignment... assignments) {
        return new ScheduleUse(FakeBackend.OFFICE, List.of(), new ActiveAssignments(List.of(assignments)));
    }

    @Test
    void namesThePersonOrTheDepartment() {
        assertEquals("Ana Suárez", holders.of(new Assignee.Person("0101")));
        assertEquals("0999", holders.of(new Assignee.Person("0999")));
        assertEquals("Departamento Oficina", holders.of(new Assignee.Department("Oficina")));
    }

    @Test
    void countsOnlyActivePeople() {
        assertEquals("Departamento Urgencias · 0 personas", holders.summaryOf(use(to(new Assignee.Department("Urgencias"))), TODAY));
        assertEquals("Ana Suárez, Departamento Oficina y 1 más · 1 persona",
                holders.summaryOf(use(to(new Assignee.Person("0101")), to(new Assignee.Department("Oficina")), to(new Assignee.Department("Urgencias"))), TODAY));
        assertEquals("Sin asignar", holders.summaryOf(use(), TODAY));
    }

    @Test
    void peopleWithTheirOwnScheduleAreNotCountedInTheDepartment() {
        Assignment own = new Assignment(new Assignee.Person("0101"), "s2", TODAY, Optional.empty());
        assertEquals("Departamento Oficina · 0 personas", holders.summaryOf(use(to(new Assignee.Department("Oficina")), own), TODAY));
    }

    @Test
    void personAssignmentCountsForTheirDepartment() {
        assertTrue(holders.areIn("Oficina", List.of(to(new Assignee.Person("0101")))));
        assertFalse(holders.areIn("Urgencias", List.of(to(new Assignee.Person("0101")))));
    }
}
