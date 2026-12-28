package software.ulpgc.attendance.adminapp.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActiveAssignmentsTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private static final Assignee ANA = new Assignee.Person("0101");
    private static final Assignee OFFICE = new Assignee.Department("Oficina");

    private static Assignment to(Assignee assignee, String schedule, LocalDate start) {
        return new Assignment(assignee, schedule, start, Optional.empty());
    }

    private static Optional<String> scheduleOfAna(Assignment... assignments) {
        return new ActiveAssignments(List.of(assignments)).applicableTo(FakeBackend.ANA).map(Assignment::scheduleId);
    }

    @Test
    void personalAssignmentGoesBeforeTheDepartment() {
        assertEquals(Optional.of("s1"), scheduleOfAna(to(ANA, "s1", TODAY.minusDays(9)), to(OFFICE, "s2", TODAY)));
        assertEquals(Optional.of("s2"), scheduleOfAna(to(OFFICE, "s2", TODAY)));
    }

    @Test
    void latestStartGoesFirstAndThenTheLastRegistered() {
        assertEquals(Optional.of("s1"), scheduleOfAna(to(ANA, "s1", TODAY), to(ANA, "s2", TODAY.minusDays(1))));
        assertEquals(Optional.of("s2"), scheduleOfAna(to(ANA, "s1", TODAY), to(ANA, "s2", TODAY)));
    }

    @Test
    void nobodyElseIsIncluded() {
        assertEquals(Optional.empty(), scheduleOfAna(to(new Assignee.Department("Urgencias"), "s1", TODAY)));
    }
}
